package com.example.bot;

import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.requests.GatewayIntent;
import net.dv8tion.jda.api.entities.Activity;
import net.dv8tion.jda.api.events.session.ReadyEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import javax.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class BotMain {
    private static final List<ScrimRecord> records = new ArrayList<>();
    private static final Logger logger = LoggerFactory.getLogger(BotMain.class);

    @Autowired
    private BotListener botListener;

    @PostConstruct
    public void startBot() {
        try {
            String token = System.getenv("OW_SCRIM_BOT_TOKEN");
            if (token == null || token.isEmpty()) {
                throw new IllegalStateException("Discord Bot Token (OW_SCRIM_BOT_TOKEN) が設定されていません。");
            }
            JDABuilder.createDefault(token)
                .enableIntents(GatewayIntent.MESSAGE_CONTENT)
                .setActivity(Activity.playing("Scrim Tracker"))
                .addEventListeners(botListener)
                .build()
                .awaitReady();
            logger.info("Discord Bot started successfully.");
        } catch (Exception e) {
            logger.error("Discord Botの起動に失敗しました", e);
        }
    }
    // Scrim記録用Listener
    @Component
    public class BotListener extends ListenerAdapter {
        @Autowired
        private ScrimRecordRepository scrimRecordRepository;
        @Override
        public void onReady(ReadyEvent event) {
            logger.info("Discord Bot is ONLINE!");
        }

        @Override
        public void onMessageReceived(MessageReceivedEvent event) {
            String msg = event.getMessage().getContentRaw();
            List<ScrimRecord> allRecords = scrimRecordRepository.findAll();
            if (msg.startsWith("/scrim add ")) {
                String[] args = msg.substring(11).split(" ", 5);
                if (args.length < 5) {
                    event.getChannel().sendMessage("記録形式: /scrim add マップ名 敵チーム名 ランク 勝敗(勝/負) フィードバック").queue();
                    return;
                }
                String map = args[0];
                String team = args[1];
                String rank = args[2];
                boolean win = args[3].equals("勝");
                String feedback = args[4];
                ScrimRecord record = new ScrimRecord(map, team, rank, LocalDateTime.now(), feedback, win);
                scrimRecordRepository.save(record);
                event.getChannel().sendMessage("記録しました: " + record.toString()).queue();
            }
            if (msg.equals("/scrim list")) {
                if (allRecords.isEmpty()) {
                    event.getChannel().sendMessage("記録はありません。").queue();
                } else {
                    StringBuilder sb = new StringBuilder();
                    for (ScrimRecord r : allRecords) {
                        sb.append(r.toString()).append("\n");
                    }
                    event.getChannel().sendMessage(sb.toString()).queue();
                }
            }
            if (msg.equals("/scrim stats")) {
                if (allRecords.isEmpty()) {
                    event.getChannel().sendMessage("記録がありません。").queue();
                } else {
                    java.util.Map<String, int[]> stats = new java.util.HashMap<>();
                    for (ScrimRecord r : allRecords) {
                        stats.putIfAbsent(r.getMapName(), new int[]{0, 0});
                        stats.get(r.getMapName())[1]++;
                        if (r.isWin()) stats.get(r.getMapName())[0]++;
                    }
                    StringBuilder sb = new StringBuilder();
                    sb.append("マップごとの勝率:\n");
                    for (String map : stats.keySet()) {
                        int win = stats.get(map)[0];
                        int total = stats.get(map)[1];
                        double rate = total > 0 ? (win * 100.0 / total) : 0.0;
                        sb.append(String.format("%s: %d勝/%d試合 (%.1f%%)\n", map, win, total, rate));
                    }
                    event.getChannel().sendMessage(sb.toString()).queue();
                }
            }
            if (msg.startsWith("/scrim delete ")) {
                String numStr = msg.substring(14).trim();
                try {
                    int idx = Integer.parseInt(numStr) - 1;
                    if (idx < 0 || idx >= allRecords.size()) {
                        event.getChannel().sendMessage("指定番号の記録はありません。").queue();
                    } else {
                        ScrimRecord removed = allRecords.get(idx);
                        scrimRecordRepository.deleteById(removed.getId());
                        event.getChannel().sendMessage("削除しました: " + removed.toString()).queue();
                    }
                } catch (NumberFormatException e) {
                    event.getChannel().sendMessage("削除形式: /scrim delete [番号]（/scrim listで確認）").queue();
                }
            }
            if (msg.startsWith("/scrim edit ")) {
                String[] args = msg.substring(12).split(" ", 6);
                if (args.length < 6) {
                    event.getChannel().sendMessage("編集形式: /scrim edit [番号] マップ名 敵チーム名 ランク 勝敗(勝/負) フィードバック").queue();
                    return;
                }
                try {
                    int idx = Integer.parseInt(args[0]) - 1;
                    if (idx < 0 || idx >= allRecords.size()) {
                        event.getChannel().sendMessage("指定番号の記録はありません。").queue();
                        return;
                    }
                    ScrimRecord old = allRecords.get(idx);
                    String map = args[1];
                    String team = args[2];
                    String rank = args[3];
                    boolean win = args[4].equals("勝");
                    String feedback = args[5];
                    ScrimRecord newRecord = new ScrimRecord(map, team, rank, java.time.LocalDateTime.now(), feedback, win);
                    newRecord.setId(old.getId());
                    scrimRecordRepository.save(newRecord);
                    event.getChannel().sendMessage("編集しました: " + newRecord.toString()).queue();
                } catch (NumberFormatException e) {
                    event.getChannel().sendMessage("編集形式: /scrim edit [番号] マップ名 敵チーム名 ランク 勝敗(勝/負) フィードバック").queue();
                }
            }
        }
    }
}
