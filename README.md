# Morphe Twitch Patches

Android版 Twitch（`tv.twitch.android.app`）向けの [Morphe](https://morphe.software) パッチ集です。個人で使うために作っています。

## 対応バージョン

| アプリ | バージョン |
| --- | --- |
| Twitch (`tv.twitch.android.app`) | **32.3.0** のみ |

難読化された名前に頼らず、文字列、リソースID、命令の並びでコードの場所を探しています。それでも、他のバージョンで動く保証はありません。

## 機能

### 横画面のチャットを隠す（Hide landscape chat）

- 横画面で、横に並ぶチャット、動画に重ねて表示するチャット、チャット入力欄、チャット切り替えボタンを表示しません。プレイヤーは画面幅いっぱいに広がります。
- アプリの「チャットを閉じた状態」を描画のときだけ使う仕組みなので、アプリに保存されたチャット表示の設定は変わりません。
- 縦画面は今までどおりです。

### 弾幕チャット（Danmaku chat）

- ライブ配信のチャットを、プレイヤーの上に右から左へ流します。文字は白、縁取りは黒です。
- チャットにはログインせず匿名（`justinfan` + 乱数）で、読み取り専用で接続します（`wss://irc-ws.chat.twitch.tv`）。こちらから発言することはありません。
- 流れる文字はタッチを受け取らないので、プレイヤーはいつもどおり操作できます。
- エモートは文字のまま表示します。
- 次の場合は切断します。
  - 横画面でないとき（縦画面で流す設定がオフの場合）
  - プレイヤーを閉じたとき、チャンネルを切り替えたとき
  - アプリがバックグラウンドに回ったとき
  - ピクチャーインピクチャー、ミニプレイヤーのとき
- 切断されたときは、間隔を空けながら再接続します。

### 設定

Twitch アプリの「設定」メニューの一番下に **「Morphe Twitch パッチの設定」** が追加されます。

| 項目 | 初期値 |
| --- | --- |
| 横画面でチャットを隠す | オン |
| 弾幕を表示する | オン |
| 縦画面でも流す | オフ |
| 文字サイズ | 20sp（12〜40） |
| 速度 | 100%（50〜250） |
| 不透明度 | 85%（20〜100） |
| 表示領域 | 全体 / 上半分 / 上1/3 |
| 最大同時表示数 | 40（5〜150） |

### 動画広告のブロック（準備中）

次の段階で実装する予定です。使う場合は下の「注意」を必ず読んでください。

## 使い方

### Morphe Manager で使う

Morphe Manager に次の URL をパッチの取得元として追加してください。

https://github.com/luckylunch6727/morphe-twitch-patches

<a href="https://morphe.software/add-source?github=luckylunch6727/morphe-twitch-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

パッチは GitHub の Releases から配布されます。リリースがまだ無いうちは、Manager にパッチが表示されません。

### パソコンでパッチを当ててインストールする

必要なもの：JDK 17 以上、Android SDK（`adb`）、GitHub の PAT（`read:packages`）を `~/.gradle/gradle.properties` に `gpr.user` と `gpr.key` で設定してあること。

1. APKMirror から Twitch 32.3.0 の `.apkm` を取得して `apk/` に置きます。
2. スマートフォンの USB デバッグをオンにして、パソコンにつなぎます。
3. 次を実行します。

```powershell
./scripts/patch-and-install.ps1
```

macOS / Linux では `./scripts/patch-and-install.sh` を使います。

スクリプトは、ビルド、Morphe Desktop CLI のダウンロード（`tools/` に無いとき）、パッチ適用、`adb install` を順に行います。インストールせずに APK だけ作るときは `-NoInstall`（sh は `--no-install`）を付けます。

**注意**
- Play ストア版の Twitch が入っていると、署名が違うためインストールできません。先にアンインストールしてください（`adb uninstall tv.twitch.android.app`）。
- 署名鍵は `tools/morphe-data/morphe.keystore` に作られます。鍵が変わると上書きインストールできなくなるので、このファイルは消さずに取っておいてください。

## 注意

- **自己責任で使ってください。** このパッチ集は Twitch とは関係がありません。アプリの改造は Twitch の利用規約に反するおそれがあります。
- **広告ブロック機能は個人で使うためのものです。** 使ったことで生じた結果は、すべて使った人の責任です。
- **プロキシを設定すると、再生リストの取得が第三者のサーバーを通ります。** 視聴しているチャンネルなどがプロキシの運営者に知られます。信頼できるプロキシだけを使ってください。初期設定ではプロキシは空で、使いません。
- パッチを当てた APK は公開、配布しないでください。

## パッチ一覧

<!-- PATCHES_START -->

<!-- このセクションは release.yml がリリースを作るときに自動で書き換えます。手で編集しないでください。 -->

最初のリリースを作ると、ここにパッチの一覧が表示されます。

<!-- PATCHES_END -->

## 開発

```powershell
./gradlew build
```

`patches/build/libs/patches-<version>.mpp` ができます。

- `patches/`：パッチ本体（Kotlin）。アプリへの差し込みは最小限にしています。
- `extensions/twitch/`：アプリに追加されるコード（Java）。接続、描画、設定画面などの処理はここにあります。
- `apk/`、`build/`、`tools/` は Git の管理対象外です。

## ライセンス

[GNU General Public License v3.0](LICENSE)
