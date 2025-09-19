package com.example.bot;

import org.springframework.stereotype.Controller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Controller
public class ScrimController {
    @Autowired
    private ScrimRecordRepository scrimRecordRepository;
    private static final List<String> mapOptions = Arrays.asList("ハバナ", "キングスロウ", "ドーラド", "ルート66", "ヌンバニ", "その他");
    private static final List<String> rankOptions = Arrays.asList("GM", "マスター", "ダイヤ", "プラチナ", "ゴールド", "その他");

    @GetMapping("/scrim")
    public String showForm(Model model) {
        model.addAttribute("mapOptions", mapOptions);
        model.addAttribute("rankOptions", rankOptions);
        return "scrim_form";
    }

    @PostMapping("/scrim/add")
    public String addRecord(
            @RequestParam String enemyTeamName,
            @RequestParam String enemyTeamRank,
            @RequestParam List<String> maps,
            @RequestParam List<String> results,
            @RequestParam String memo,
            Model model) {
        for (int i = 0; i < maps.size(); i++) {
            boolean win = "勝ち".equals(results.get(i));
            ScrimRecord record = new ScrimRecord(maps.get(i), enemyTeamName, enemyTeamRank, java.time.LocalDateTime.now(), memo, win);
            scrimRecordRepository.save(record);
        }
        model.addAttribute("message", "記録を追加しました");
        model.addAttribute("mapOptions", mapOptions);
        model.addAttribute("rankOptions", rankOptions);
        return "scrim_form";
    }

    @GetMapping("/scrim/list")
    public String showList(Model model) {
    model.addAttribute("records", scrimRecordRepository.findAll());
        return "scrim_list";
    }
}
