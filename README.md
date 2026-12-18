# Monopoli

Namizna igra **Monopoli**, razvita v ogrodju **libGDX** z arhitekturo **Ashley ECS (Entity-Component-System)** za igralni svet in **Scene2d** za uporabniški vmesnik ter zaslone (Desktop LWJGL3 in Android).

## Kratka predstavitev

- **Dinamika igre:** Upravljanje s tveganjem (koliko denarja vložiti v nepremičnine in koliko prihraniti za najemnine), taktično zbiranje monopolov (barvnih skupin) in postopno izločanje nasprotnikov do zmage zadnjega preživelega igralca.
- **Mehanika igre:** Metanje dveh kock in animirano premikanje po 24-poljni slovenski igralni plošči, nakup prostih nepremičnin in postaj (*Slovenske železnice*, *Avtobusna postaja*), plačevanje najemnine, gradnja zelenih hiš (1–4) in rdečih hotelov ob zbranem barvnem kompletu, zastava/odkup nepremičnin (hipoteka), vlečenje kartic *Priložnost*, odhod v zapor (izhod z dvojčkom, varščino ali kartico), nagradni sklad *Free Parking* in bankrot.
- **Elementi igre:** Krožna igralna plošča (24 polj: Start, 14 mest v 7 barvnih skupinah, 2 postaji, 3 polja Priložnost, Davek banke, Zapor, Free Parking, Pojdi v zapor), 3 igralne figurice (`fox`, `cat1` Nyan Cat, `cat2` Pink Panther), dve kocki, bankovci in kovanci, hiše in hoteli, kartice dogodkov, lastniški pregled polja ter sistem delcev s kovanci.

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
  - Sistem delcev: `assets/particles/coins.p` s sličico `assets/particles/coin.png` (naložen prek `AssetManager`).
  - Preobleka (UI skin): **Flat Earth UI** (`assets/ui/flat-earth-ui.json`) iz repozitorija `czyzby/gdx-skins`.
- **Upravljanje virov:** Vsi viri se nalagajo preko enotne instance razreda `AssetManager` z uporabo razredov v paketu `si.um.feri.monopoli.assets` (`AssetPaths`, `AssetDescriptors`, `RegionNames`) ter blokirajočega klica `finishLoading()`.

## Zasloni, nastavitve, JSON lestvica in zvok (Nalogi 7 in 8)

Glavni razred `MonopoliGame` deduje iz `Game` in preklaplja med zasloni iz paketa `si.um.feri.monopoli.screen` (vsi dedujejo iz `ScreenAdapter` in uporabljajo gradnike **Scene2d**):

- **`IntroScreen`:** Uvodna tematska Monopoli animacija z uporabo razreda `Actions` (razdeljevanje kartic ulic v pahljačo, padec zelenih hiš in rdečega hotela, met dveh kock, poskakovanje igralne figurice, razpršitev bankovcev/kovancev in prikaz naslova igre).
- **`MenuScreen`:** Glavni meni z izbirami **PLAY**, **LEADERBOARD**, **SETTINGS** in **QUIT** ter predvajanjem menijske glasbe (`background.mp3`).
- **`LeaderboardScreen`:** Prikaz lestvice rezultatov (`Table` + `ScrollPane`) s poravnanimi stolpci (uvrstitev, žeton, ime igralca, število nepremičnin, premoženje) in gumbom za vrnitev v meni. Podatke (22+ zapisov) bere iz ločene JSON datoteke `leaderboard.json` prek `GameManager`, zmagovalec odigrane igre pa se samodejno zapiše na lestvico.
- **`SettingsScreen`:** Nastavitve igre (število igralcev `2`/`3`, igranje proti **AI nasprotnikom** ali lokalno, začetni kapital `1,000`/`1,500`/`2,000 EUR`, izbira igralne figurice) ter ločen vklop/izklop in glasnost za **glasbo** in **zvočne učinke**. Vse nastavitve se trajno shranijo prek `com.badlogic.gdx.Preferences` v razredu `GameManager`.
- **`GameScreen`:** Celotna igra Monopoli, ki združuje **Ashley ECS (`PooledEngine`)** za igralno ploščo in pravila ter **Scene2d HUD** in `InputMultiplexer` za gumbe, prikaz igralcev, dnevnik dogodkov in klikanje polj na plošči. Predvaja ločeno igralno glasbo (`gameplay.mp3`).

## Arhitektura Ashley ECS (`si.um.feri.monopoli.ecs`)

Igralni svet sledi vzorcu **Entity-Component-System** z uporabo knjižnice **Ashley** (`PooledEngine`) in strogega ločevanja odgovornosti (SoC):

- **Komponente (`ecs.component`) — čisti podatki:**
  - `PositionComponent` (položaj, velikost, rotacija, skala),
  - `TextureComponent` (teksturna regija, barva, globina),
  - `TileComponent` (indeks polja, tip, barvna skupina, cena, najemnina, lastnik, število hiš/hotela, hipoteka),
  - `PlayerComponent` (denar, položaj, figurica, AI zastavica, zapor, kartice za izhod iz zapora, bankrot),
  - `MovementComponent` (animacija premikanja figurice korak za korakom z lokom skoka),
  - `DiceComponent` (stanje in animacija metanja dveh kock),
  - `FloatingTextComponent` (lebdeča besedilna obvestila `+200 EUR`, `-85 EUR`, `HOTEL!`),
  - `ParticleComponent` (aktivni delci kovancev `coins.p`).
- **Pomožni razredi (`ecs`):** `Mappers` (`ComponentMapper` za O(1) dostop), `MonopolyState` (stanje igre in `TurnPhase`), `EntityFactory` (sestavljanje vseh entitet), `TileType`, `ColorGroup`, `AudioHooks` (ločen vmesnik za zvok).
- **Sistemi (`ecs.system`) — logika in izris:**
  - `DiceSystem`: animira vrtenje kock in določi končni met,
  - `MovementSystem`: korak za korakom premika figurice po obodu plošče in nagrajuje prehod čez `START`,
  - `TurnRulesSystem`: izvaja vsa pravila Monopolija (nakup, najemnine, monopoli, enakomerna gradnja hiš/hotelov, hipoteke, kartice *Priložnost*, zapor, samodejna likvidacija dolga, bankrot, zmaga in shranjevanje rezultata v `leaderboard.json`),
  - `AiPlayerSystem`: samodejno vodi poteze računalniških nasprotnikov (nakup, gradnja na monopolih, pobeg iz zapora),
  - `EffectsSystem`: posodablja in odstranjuje lebdeča besedila ter sisteme delcev,
  - `BoardRenderSystem`: izrisuje 24-poljno ploščo, hišice/hotele, lastniški pregled polja (kartico), vrteči se kocki, igralne figurice, delce in lebdeča obvestila.

## Uporaba umetne inteligence

- **Ročno izdelani deli:**
  - Izbira in zasnova igre ter opis pravil, dinamike, mehanike in elementov.
  - Prilagajanje velikosti ikon in obdelava rastrskih slik v programu **GIMP**.
  - Oblikovanje in izdelava barvnih kartic mest za Monopoli v programu **Inkscape**.
  - Priprava zvočnih virov (vključno z igralno glasbo `gameplay.mp3`, pridobljeno z YouTuba), pisave (Hiero) in začetne strukture projekta.
- **Deli, razviti s pomočjo umetne inteligence:**
  - Preoblikovanje glavnega razreda `MonopoliGame` (`Game`, `AssetManager`, `SpriteBatch`, preklapljanje glasbe, zvočni učinki), `GameConfig` in `GameManager` (`Preferences` + JSON lestvica `leaderboard.json`).
  - Implementacija Scene2d zaslonov (`IntroScreen` z animacijo `Actions`, `MenuScreen`, `LeaderboardScreen`, `SettingsScreen`) in integracija preobleke **Flat Earth UI** iz `czyzby/gdx-skins`.
  - Celotna **Ashley ECS** implementacija igre Monopoli (`ecs`, `ecs.component`, `ecs.system` — vključno z logiko pravil, AI nasprotniki, izrisom plošče in integracijo Scene2d HUD-a v `GameScreen`).
  - Sinteza zvočnih učinkov (`dice_roll.wav`, `cash_win.wav`), priprava delčne sličice (`assets/particles/coin.png`), popravek pakiranja kock v `AssetPacker` (`settings.useIndexes = false`) in dopolnitev `README.md`.

## Zagon (Desktop)

```bash
./gradlew :lwjgl3:run
```
