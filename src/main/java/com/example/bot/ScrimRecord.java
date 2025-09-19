
package com.example.bot;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
public class ScrimRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String mapName;
    private String enemyTeamName;
    private String enemyTeamRank;
    private LocalDateTime dateTime;
    private String feedback;
    private boolean win; // true: 勝ち, false: 負け

    public ScrimRecord() {}

    public ScrimRecord(String mapName, String enemyTeamName, String enemyTeamRank, LocalDateTime dateTime, String feedback, boolean win) {
        this.mapName = mapName;
        this.enemyTeamName = enemyTeamName;
        this.enemyTeamRank = enemyTeamRank;
        this.dateTime = dateTime;
        this.feedback = feedback;
        this.win = win;
    }

    public Long getId() { return id; }
    public String getMapName() { return mapName; }
    public String getEnemyTeamName() { return enemyTeamName; }
    public String getEnemyTeamRank() { return enemyTeamRank; }
    public LocalDateTime getDateTime() { return dateTime; }
    public String getFeedback() { return feedback; }
    public boolean isWin() { return win; }

    public void setId(Long id) { this.id = id; }
    public void setMapName(String mapName) { this.mapName = mapName; }
    public void setEnemyTeamName(String enemyTeamName) { this.enemyTeamName = enemyTeamName; }
    public void setEnemyTeamRank(String enemyTeamRank) { this.enemyTeamRank = enemyTeamRank; }
    public void setDateTime(LocalDateTime dateTime) { this.dateTime = dateTime; }
    public void setFeedback(String feedback) { this.feedback = feedback; }
    public void setWin(boolean win) { this.win = win; }

    @Override
    public String toString() {
        return String.format("[%s] vs %s (%s) %s 勝敗: %s\nフィードバック: %s",
                dateTime, enemyTeamName, enemyTeamRank, mapName, win ? "勝ち" : "負け", feedback);
    }
}
