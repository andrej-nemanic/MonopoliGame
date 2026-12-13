# Monopoli

Namizna igra **Monopoli**, razvita v ogrodju **libGDX** (Scene2d, Ashley, Freetype, Tools) za namizje (LWJGL3) in Android.

## Kratka predstavitev

- **Dinamika igre:** Upravljanje s tveganjem (koliko denarja vložiti v nepremičnine in koliko prihraniti za najemnine), taktično zbiranje monopolov (barvnih skupin) in postopno izločanje nasprotnikov do zmage zadnjega preživelega igralca.
- **Mehanika igre:** Metanje kock in premikanje po plošči, nakup prostih nepremičnin, plačevanje najemnine, gradnja hiš ali hotelov ob zbranem barvnem kompletu, vlečenje kartic z naključnimi dogodki, odhod v zapor in bankrot.
- **Elementi igre:** Igralna plošča (polja z nepremičninami, postajami, davki, zaporom, Startom), igralne figure (žetoni), dve kocki, bankovci in kovanci, hiše in hoteli, kartice (*Priložnost* in *Državna blagajna*) ter lastniški listi.

## Priprava virov

- **Grafični viri in `TextureAtlas`:**
  - Surove slike so shranjene v `lwjgl3/assets-raw/gameplay/` in zapakirane z razredom `AssetPacker` (`TexturePacker`) v `assets/gameplay/gameplay.atlas` in `assets/gameplay/gameplay.png`.
  - Velikost ikon in igralnih sličic je bila urejena in prilagojena v urejevalniku **GIMP**.
  - Kartice za mesta/ulice v Monopoliju (`card_blue`, `card_brown`, `card_cyan`, `card_green`, `card_purple`, `card_red`, `card_yellow`) so bile izdelane v vektorskem urejevalniku **Inkscape**.
- **Ostali viri:**
  - Pisava: `assets/font/font.fnt` in `assets/font/font.png` (izdelana z orodjem **Hiero**).
  - Zvočni učinki in glasba: `assets/sounds/cardFlip.mp3`, `assets/sounds/step.mp3`, `assets/music/background.mp3`.
  - Sistem delcev: `assets/particles/coins.p`.
  - Preobleka (UI skin): **Flat Earth UI** (`assets/ui/flat-earth-ui.json`) iz repozitorija `czyzby/gdx-skins`.
- **Upravljanje virov:** Vsi viri se nalagajo preko enotne instance razreda `AssetManager` z uporabo razredov v paketu `si.um.feri.monopoli.assets` (`AssetPaths`, `AssetDescriptors`, `RegionNames`) ter blokirajočega klica `finishLoading()`.

## Zasloni in uporabniški vmesnik

Glavni razred `MonopoliGame` deduje iz `Game` in preklaplja med zasloni iz paketa `si.um.feri.monopoli.screen` (vsi dedujejo iz `ScreenAdapter` in uporabljajo gradnike **Scene2d**):

- **`IntroScreen`:** Uvodna tematska Monopoli animacija z uporabo razreda `Actions` (razdeljevanje kartic ulic v pahljačo, padec zelenih hiš in rdečega hotela, met dveh kock, poskakovanje igralne figurice, razpršitev bankovcev/kovancev in prikaz naslova igre).
- **`MenuScreen`:** Glavni meni z izbirami **PLAY**, **LEADERBOARD**, **SETTINGS** in **QUIT** ter glasbo v ozadju.
- **`LeaderboardScreen`:** Prikaz lestvice rezultatov odigranih iger (`Table` + `ScrollPane`) s poravnanimi stolpci (uvrstitev, žeton, ime igralca, število nepremičnin, premoženje) in gumbom za vrnitev v meni.
- **`SettingsScreen`:** Nastavitve zvočnih učinkov, glasbe, števila igralcev in izbire igralne figurice (shranjevanje prek `GameManager`).
- **`GameScreen`:** Osnovni predogled igralnega zaslona s prikazom stanja igralca, testnim metom kock in vrnitvijo v glavni meni.

## Uporaba umetne inteligence

- **Ročno izdelani deli:**
  - Izbira in zasnova igre ter opis pravil, dinamike, mehanike in elementov.
  - Prilagajanje velikosti ikon in obdelava rastrskih slik v programu **GIMP**.
  - Oblikovanje in izdelava barvnih kartic mest za Monopoli v programu **Inkscape**.
  - Priprava zvočnih virov, pisave (Hiero) in začetne strukture projekta.
- **Deli, razviti s pomočjo umetne inteligence:**
  - Preoblikovanje glavnega razreda `MonopoliGame` (dedovanje iz `Game`, deljeni `AssetManager` in `SpriteBatch`), priprava `GameConfig` in `GameManager`.
  - Implementacija Scene2d zaslonov (`IntroScreen` z večstopenjsko animacijo `Actions`, `MenuScreen`, `LeaderboardScreen`, `SettingsScreen`, `GameScreen`) in integracija preobleke **Flat Earth UI** iz `czyzby/gdx-skins`.
  - Popravek pakiranja regij kock v `AssetPacker` (`settings.useIndexes = false`) ter uskladitev poti v `AssetPaths`.
  - Dopolnitev in strukturiranje dokumentacije `README.md`.

## Zagon (Desktop)

```bash
./gradlew :lwjgl3:run
```
