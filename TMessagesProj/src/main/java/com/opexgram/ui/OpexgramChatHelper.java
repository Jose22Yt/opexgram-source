package com.opexgram.ui;

import static org.telegram.messenger.LocaleController.getString;

import android.content.Context;
import android.text.TextUtils;

import com.opexgram.ai.OpexgramAiClient;
import com.opexgram.core.ChatExportService;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.BulletinFactory;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Clean in-chat bridge for OpexGram AI actions (Summarize / Fact-Check) and HTML Chat Export.
 */
public final class OpexgramChatHelper {

    private OpexgramChatHelper() {}

    public static void runAiOnMessage(BaseFragment fragment, MessageObject message, boolean isFactCheck) {
        if (fragment == null || fragment.getParentActivity() == null || message == null) {
            return;
        }
        CharSequence rawText = message.messageText;
        if (TextUtils.isEmpty(rawText) && message.caption != null) {
            rawText = message.caption;
        }
        if (TextUtils.isEmpty(rawText)) {
            return;
        }
        final String text = rawText.toString().trim();
        final String title = getString(isFactCheck ? R.string.OpexgramAiFactCheck : R.string.OpexgramAiSummary);

        BulletinFactory.of(fragment).createSimpleBulletin(R.raw.info, title + "…").show();

        OpexgramAiClient.AiCallback cb = (response, error) -> {
            Context ctx = fragment.getParentActivity();
            if (ctx == null) return;
            if (error != null) {
                BulletinFactory.of(fragment).createSimpleBulletin(R.raw.error, error).show();
                return;
            }
            AlertDialog.Builder builder = new AlertDialog.Builder(ctx);
            builder.setTitle(title);
            builder.setMessage(response);
            builder.setPositiveButton(getString(R.string.Copy), (d, w) -> {
                AndroidUtilities.addToClipboard(response);
                BulletinFactory.of(fragment).createCopyBulletin(getString(R.string.TextCopied)).show();
            });
            builder.setNegativeButton(getString(R.string.Close), null);
            fragment.showDialog(builder.create());
        };

        if (isFactCheck) {
            OpexgramAiClient.factCheck(text, cb);
        } else {
            OpexgramAiClient.summarize(text, cb);
        }
    }

    public static void exportLoadedMessages(BaseFragment fragment, String chatTitle, List<MessageObject> messages) {
        if (fragment == null || fragment.getParentActivity() == null) {
            return;
        }
        BulletinFactory.of(fragment).createSimpleBulletin(R.raw.info, getString(R.string.OpexgramExportingChat)).show();

        List<ChatExportService.ExportMessage> exportList = new ArrayList<>();
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US);
        if (messages != null) {
            for (int i = messages.size() - 1; i >= 0; i--) {
                MessageObject m = messages.get(i);
                if (m == null || m.messageOwner == null) continue;
                String body = m.messageText != null ? m.messageText.toString()
                        : (m.caption != null ? m.caption.toString() : "");
                if (TextUtils.isEmpty(body)) continue;
                String sender = m.isOutOwner() ? "Me" : ("ID " + m.getFromChatId());
                String time = fmt.format(new Date(m.messageOwner.date * 1000L));
                exportList.add(new ChatExportService.ExportMessage(sender, time, body));
            }
        }

        ChatExportService.exportChatAsync(chatTitle != null ? chatTitle : "OpexGram_Chat", exportList, (outFile, err) ->
            AndroidUtilities.runOnUIThread(() -> {
                if (fragment.getParentActivity() == null) return;
                if (err != null || outFile == null) {
                    BulletinFactory.of(fragment).createSimpleBulletin(R.raw.error, err != null ? err.getMessage() : "Export failed").show();
                } else {
                    BulletinFactory.of(fragment).createSimpleBulletin(R.raw.info, getString(R.string.OpexgramExportDone) + ": " + outFile.getName()).show();
                }
            })
        );
    }
}
