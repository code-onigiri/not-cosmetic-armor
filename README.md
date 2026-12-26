# Not Cosmetic Armor

<img src="src/main/resources/logo.png" width="128" alt="Not Cosmetic Armor">

[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-3c8527)](https://www.minecraft.net/)
[![NeoForge](https://img.shields.io/badge/NeoForge-21.1-f16436)](https://neoforged.net/)
[![Java](https://img.shields.io/badge/Java-21-007396)](https://adoptium.net/)
[![License](https://img.shields.io/badge/License-MIT-blue)](LICENSE)
[![build](https://github.com/code-onigiri/not-cosmetic-armor/actions/workflows/build.yml/badge.svg)](https://github.com/code-onigiri/not-cosmetic-armor/actions/workflows/build.yml)
[![release](https://img.shields.io/github/v/release/code-onigiri/not-cosmetic-armor)](https://github.com/code-onigiri/not-cosmetic-armor/releases)

Cosmetic Armor Reworked のコスメ枠に入れた装備を、見た目だけでなく、実際に着ている装備として扱う 1.21.1 NeoForge 向けのアドオンです。
コスメ枠の防具の防御力が加算され、エンチャントが効き、MOD 側の「この装備を着ているか」という判定にもコスメ装備が見えるようになります。

> **English**: An addon for [Cosmetic Armor Reworked](https://www.curseforge.com/minecraft/mc-mods/cosmetic-armor-reworked)
> that makes cosmetic armor actually work on 1.21.1 NeoForge: armor attributes, enchantments, item ticks,
> durability and mod equip checks. CAR is required on both client and server.
> Download the jar from [Releases](https://github.com/code-onigiri/not-cosmetic-armor/releases).

![third person](docs/img/third-person.png)

*インベントリの防具スロットは実装備（ダイヤ）、体に描かれているのはコスメ枠の金の胸当て。見た目と中身の層が分かれています。*

## 動作環境

| 項目 | バージョン |
|---|---|
| Minecraft | 1.21.1 |
| NeoForge | 21.1.264 以上の 21.1 系 |
| Java | 21 |
| 必須 | [Cosmetic Armor Reworked 1.21.1-v1-neoforge](https://www.curseforge.com/minecraft/mc-mods/cosmetic-armor-reworked/files/5610814) |

## 導入

クライアントとサーバーの両方の `mods/` に、上記の CAR と `notcosmeticarmor-1.21.1-<version>.jar` を入れます。
同じ Minecraft バージョンでも Forge 用の CAR は使えません。1.20.1 Forge 版は `main` ブランチです。

導入できているかは `/notcosmeticarmor status`（権限レベル 2 以上）で確認できます。
`car: detected` と `mode=INTERLEAVE` が出ていれば正常です。

## できること

- コスメ防具の防御力・防具強度・ノックバック耐性・移動速度などを、実装備の属性に加算します。加算用の識別子はプレイヤーとスロットごとに分けているので、実装備の属性と重複しません。
- ダメージ軽減（Protection）、落下軽減（Feather Falling）、棘（Thorns）、水中呼吸（Respiration）など、バニラのエンチャントがコスメ防具でも有効になります。同じスロットの実装備のエンチャントとも合算されます。
- エリトラの滑翔、カメの甲羅の水中呼吸、MOD の「この装備を着ているか」という判定にも、コスメ装備が見えます。
- コスメ枠のアイテムにもクライアントとサーバーの両方で `inventoryTick` が走ります。
- jetpack のように速度を変える装備は、その動きが画面にも反映されます。
- 実装備が耐久ダメージを受けると、同じスロットのコスメ装備も同じ量だけ減ります。Unbreaking の計算や、壊れたときに消える挙動も実装備と同じです。`status` の `dmg=` で両方の耐久値を確認できます。
- Mekanism のように、メカスーツを着ている前提で能力を判定する MOD では、コスメ枠の装備がメカスーツの判定を隠してしまいます。そこで既定では、`mekanism` の装備が実装備枠にあるスロットに限り、MOD から見える装備を実装備に戻します。対象は設定で増減できます。

## できないこと

- 見た目の差し替えは従来どおり CAR が担当します。本 MOD は描画に関与しません。
- コスメの下にある実装備も、これまでどおり tick されます。
- エンチャントによる軽減はバニラの規則どおり、EPF の合計 20（最大 80%）で頭打ちです。実装備とコスメに積んでも上限は変わりません。
- インベントリを直接読む MOD ではコスメ装備が見えない場合があります。

## 互換性

- ProjectE のジェム装備判定と Sophisticated Backpacks の胸装備探索に個別対応しています。ProjectE 1.1.0 のブーツはジャンプ長押しで上昇する仕様で、クリエイティブ飛行は付与しません。
- 1.20.1 Forge 専用の fantasy_ending / EndingLib 連携は含みません。旧版の検証結果は [1.20.1 版 README](https://github.com/code-onigiri/not-cosmetic-armor/blob/main/README.md) を参照してください。

## 設定

設定ファイルは `config/notcosmeticarmor-server.toml`（サーバー側）です。

| キー | 既定 | 説明 |
|---|---|---|
| `general.enabled` | true | MOD 全体の有効・無効 |
| `behavior.mirrorAttributes` | true | コスメ防具の属性を実装備に加算する |
| `behavior.overrideQueries` | true | コスメ防具を「着ている防具」として返す（エンチャントや MOD の判定に反映する） |
| `behavior.interleave` | true | tick の内側でもコスメ装備を見せる |
| `behavior.tickCosmeticItems` | true | コスメ枠のアイテムを tick する |
| `behavior.cosmeticDurability` | true | 実装備が受けた耐久ダメージを、コスメ装備にも同じ量だけ入れる |
| `behavior.ignoreSkinArmorFlag` | true | CAR の skin armor フラグが立ったスロットも機能させる |
| `behavior.realPriorityNamespaces` | `["mekanism"]` | ここに挙げた名前空間の装備は、同じスロットに実装備があれば実装備を優先する |
| `compat.patchProjectE` | true | 他の装備に隠れたジェム防具も ProjectE の装備判定に含める |
| `compat.patchSophisticatedBackpacks` | true | Sophisticated Backpacks のバックパック探索にコスメ枠を足す |

`compat.*` の項目は、対応する MOD が入っていない場合は何もしません。

## コマンド

```
/notcosmeticarmor status   # 状態表示
/notcosmeticarmor cosmetic <feet|legs|chest|head> <item id|none|hand>   # コスメ枠に装備を入れる
/notcosmeticarmor probe    # 装備の取得結果をログに出す（デバッグ用）
```

権限レベル 2 以上が必要です。
`status` は CAR の検出状況、動作モード、設定値、各スロットの実装備とコスメ装備、防御力、耐久値を表示します。
`/notcosmeticarmor cosmetic chest minecraft:diamond_chestplate` で胸のコスメ枠に装備を入れ、`none` で空にします。
`hand` はメインハンドのアイテムをデータコンポーネントごとコピーします。

## ビルド

Nix を使う場合は、JDK 21 とクライアント実行用のライブラリが揃った環境でビルドできます。

```sh
nix develop
./gradlew build
# => build/libs/notcosmeticarmor-1.21.1-<version>.jar
```

Nix を使わない場合は JDK 21 を用意して `./gradlew build` を実行してください（Gradle は wrapper が取得します）。
開発用クライアントは `./gradlew runClient` です。CAR は `build.gradle` の依存に入っているので、そのまま読み込まれます。

## 謝辞

- [Cosmetic Armor Reworked](https://www.curseforge.com/minecraft/mc-mods/cosmetic-armor-reworked)（zlainsama / original by dmillerw）: コスメ枠のインベントリと描画。
- NeoForge、Mixin、ModDevGradle の開発陣。

## ライセンス

MIT（[LICENSE](LICENSE)）。Cosmetic Armor Reworked 本体は MMPL 1.0.1 で、本 MOD は同 MOD を再配布せず、依存としてのみ参照します。

不具合報告や要望は [Issues](https://github.com/code-onigiri/not-cosmetic-armor/issues) へ。
