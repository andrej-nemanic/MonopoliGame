# Monopoli

Namizna igra **Monopoli**, razvita v ogrodju **libGDX** (Scene2d, Ashley, Freetype, Tools) za namizje (LWJGL3) in Android.

## Kratka predstavitev

- **Dinamika igre:** Upravljanje s tveganjem (koliko denarja vložiti v nepremičnine in koliko prihraniti za najemnine), taktično zbiranje monopolov (barvnih skupin) in postopno izločanje nasprotnikov do zmage zadnjega preživelega igralca.
- **Mehanika igre:** Metanje kock in premikanje po plošči, nakup prostih nepremičnin, plačevanje najemnine, gradnja hiš ali hotelov ob zbranem barvnem kompletu, vlečenje kartic z naključnimi dogodki, odhod v zapor in bankrot.
- **Elementi igre:** Igralna plošča (polja z nepremičninami, postajami, davki, zaporom, Startom), igralne figure (žetoni), dve kocki, bankovci in kovanci, hiše in hoteli, kartice (*Priložnost* in *Državna blagajna*) ter lastniški listi.

## Priprava virov (Naloga 6)

- **Grafični viri in `TextureAtlas`:**
  - Surove slike so shranjene v `lwjgl3/assets-raw/gameplay/` in zapakirane z razredom `AssetPacker` (`TexturePacker`) v `assets/gameplay/gameplay.atlas` in `assets/gameplay/gameplay.png`.
  - Velikost ikon in igralnih sličic je bila urejena in prilagojena v urejevalniku **GIMP**.
  - Kartice za mesta/ulice v Monopoliju (`card_blue`, `card_brown`, `card_cyan`, `card_green`, `card_purple`, `card_red`, `card_yellow`) so bile izdelane v vektorskem urejevalniku **Inkscape**.
  - Igralne figurice so `fox`, `cat1` (Nyan Cat) in `cat2` (Pink Panther); `bus` in `train` predstavljata polji postaj na plošči.
- **Ostali viri:**
  - Pisava: `assets/font/font.fnt` in `assets/font/font.png` (izdelana z orodjem **Hiero**).
  - Glasba (`Music`): `assets/music/background.mp3` (meni) in `assets/music/gameplay.mp3` (igranje, pridobljena z YouTuba).
  - Zvočni učinki (`Sound`): `assets/sounds/dice_roll.wav`, `assets/sounds/cash_win.wav`, `assets/sounds/cardFlip.mp3`, `assets/sounds/step.mp3`.
  - Sistem delcev: `assets/particles/coins.p`.
  - Preobleka (UI skin): **Flat Earth UI** (`assets/ui/flat-earth-ui.json`) iz repozitorija `czyzby/gdx-skins`.
- **Upravljanje virov:** Vsi viri se nalagajo preko enotne instance razreda `AssetManager` z uporabo razredov v paketu `si.um.feri.monopoli.assets` (`AssetPaths`, `AssetDescriptors`, `RegionNames`) ter blokirajočega klica `finishLoading()`.

## Zasloni, nastavitve, JSON lestvica in zvok (Nalogi 7 in 8)

Glavni razred `MonopoliGame` deduje iz `Game` in preklaplja med zasloni iz paketa `si.um.feri.monopoli.screen` (vsi dedujejo iz `ScreenAdapter` in uporabljajo gradnike **Scene2d**):

- **`IntroScreen`:** Uvodna tematska Monopoli animacija z uporabo razreda `Actions` (razdeljevanje kartic ulic v pahljačo, padec zelenih hiš in rdečega hotela, met dveh kock, poskakovanje igralne figurice, razpršitev bankovcev/kovancev in prikaz naslova igre).
- **`MenuScreen`:** Glavni meni z izbirami **PLAY**, **LEADERBOARD**, **SETTINGS** in **QUIT** ter predvajanjem menijske glasbe (`Music`).
- **`LeaderboardScreen`:** Prikaz lestvice rezultatov (`Table` + `ScrollPane`) s poravnanimi stolpci (uvrstitev, žeton, ime igralca, število nepremičnin, premoženje) in gumbom za vrnitev v meni. Podatke (22 zapisov) bere iz ločene JSON datoteke `leaderboard.json` prek `GameManager`.
- **`SettingsScreen`:** Nastavitve igre (število igralcev, začetni kapital, izbira igralne figurice) ter ločen vklop/izklop in glasnost za **glasbo** in **zvočne učinke**. Vse nastavitve se trajno shranijo prek `com.badlogic.gdx.Preferences` v razredu `GameManager` in se ohranijo ob ponovnem zagonu.
- **`GameScreen`:** Igralni zaslon z ločeno glasbo med igranjem (`gameplay.mp3`), prikazom nastavitev iz `Preferences`, vsemi 7 barvnimi karticami ulic, interaktivnim metom kock (`dice_roll.wav`), nakupom ulice / bonusom ob dvojčku (`cash_win.wav`) ter shranjevanjem rezultata v `leaderboard.json`.

## Uporaba umetne inteligence

- **Ročno izdelani deli:**
  - Izbira in zasnova igre ter opis pravil, dinamike, mehanike in elementov.
  - Prilagajanje velikosti ikon in obdelava rastrskih slik v programu **GIMP**.
  - Oblikovanje in izdelava barvnih kartic mest za Monopoli v programu **Inkscape**.
  - Priprava zvočnih virov (vključno z igralno glasbo `gameplay.mp3`, pridobljeno z YouTuba), pisave (Hiero) in začetne strukture projekta.
- **Deli, razviti s pomočjo umetne inteligence:**
  - Preoblikovanje glavnega razreda `MonopoliGame` (dedovanje iz `Game`, deljeni `AssetManager` in `SpriteBatch`, preklapljanje menijske in igralne glasbe, zvočni učinki), priprava `GameConfig`.
  - Implementacija razreda `GameManager` (`Preferences` za nastavitve ter `Json` serializacija/deserializacija ločene datoteke `leaderboard.json` z razredoma `LeaderboardEntry` in `LeaderboardData`).
  - Implementacija Scene2d zaslonov (`IntroScreen` z večstopenjsko animacijo `Actions`, `MenuScreen`, `LeaderboardScreen`, `SettingsScreen`, `GameScreen`) in integracija preobleke **Flat Earth UI** iz `czyzby/gdx-skins`.
  - Sinteza zvočnih učinkov (`dice_roll.wav`, `cash_win.wav`), popravek pakiranja regij kock v `AssetPacker` (`settings.useIndexes = false`) ter uskladitev poti v `AssetPaths` in `AssetDescriptors`.
  - Dopolnitev in strukturiranje dokumentacije `README.md`.

## Zagon (Desktop)

```bash
./gradlew :lwjgl3:run
```
