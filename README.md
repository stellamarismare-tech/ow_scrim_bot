# Spring Discord Bot

最小構成のSpring Boot + JDAによるDiscord Botプロジェクトです。

## 起動方法

1. Discord Developer PortalでBotを作成し、トークンを取得
2. 環境変数 `OW_SCRIM_BOT_TOKEN` にBotのトークンを設定
3. プロジェクトルートで以下を実行

```powershell
mvn spring-boot:run
```

BotがDiscord上でオンラインになり、コンソールに「Discord Bot is ONLINE!」と表示されます。
