#!/usr/bin/env node

/**
 * Generates 005_repdb_exercises.sql from RepDB exercises.json
 * Usage: node scripts/generate-repdb-migration.mjs
 */

import { writeFileSync, readFileSync, existsSync } from 'fs';
import { join, dirname } from 'path';
import { fileURLToPath } from 'url';
import translate from 'google-translate-api-x';

const __dirname = dirname(fileURLToPath(import.meta.url));
const OUTPUT = join(__dirname, '..', 'db', 'scripts', '005_repdb_exercises.sql');
const REPDB_URL = 'https://exercise-dataset.com/exercises.json';
const IMAGE_BASE = 'https://exercise-dataset.com/';

// Category mapping: RepDB → our exercise_category enum
const CATEGORY_MAP = {
  strength: 'STRENGTH',
  cardio: 'CARDIO',
  stretching: 'FLEXIBILITY',
};

// ========== POLISH TRANSLATIONS ==========
// Key = RepDB exercise ID, Value = Polish name
const TRANSLATIONS = {
  // 90/90
  '90-90-hold': 'Pozycja 90/90 (trzymanie)',
  '90-90-switch': 'Przejście 90/90',

  // Ab / Brzuch
  'ab-wheel-rollout': 'Rolowanie kółkiem do brzuszków',
  'air-bike': 'Rower powietrzny (air bike)',

  // Archer
  'archer-pull-ups': 'Podciąganie łucznicze',
  'archer-push-ups': 'Pompki łucznicze',

  // Arnold
  'arnold-press': 'Wyciskanie Arnolda',

  // Assisted
  'assisted-dips': 'Dipy na maszynie z asystą',
  'assisted-pull-ups': 'Podciąganie z asystą na maszynie',

  // Back
  'back-extension': 'Hyperextensja (prostowanie pleców)',
  'back-lever': 'Back lever (dźwignia tylna)',

  // Balance dome
  'balance-dome-crunch': 'Brzuszki na bosu',
  'balance-dome-glute-bridge': 'Mostek pośladkowy na bosu',
  'balance-dome-plank': 'Plank na bosu',
  'balance-dome-push-up': 'Pompki na bosu',
  'balance-dome-single-leg-stand': 'Stanie na jednej nodze na bosu',
  'balance-dome-squat': 'Przysiad na bosu',
  'balance-dome-squat-hold': 'Przysiad na bosu (trzymanie)',
  'balance-dome-stand': 'Stanie na bosu',
  'balance-dome-step-up': 'Wejście na bosu',

  // Ball
  'ball-leg-curl': 'Uginanie nóg na piłce stabilizacyjnej',
  'ball-pike': 'Pike na piłce stabilizacyjnej',

  // Band / Gumy
  'band-assisted-pull-ups': 'Podciąganie z asystą gumy',
  'band-pull-apart': 'Rozciąganie gumy przed sobą',
  'band-pull-through': 'Przeciągnięcie gumy między nogami',
  'band-shoulder-external-rotation': 'Rotacja zewnętrzna barku z gumą',
  'banded-adductor-stretch': 'Rozciąganie przywodzicieli z gumą',
  'banded-ankle-stretch': 'Rozciąganie kostki z gumą',
  'banded-calf-stretch': 'Rozciąganie łydki z gumą',
  'banded-chest-stretch': 'Rozciąganie klatki z gumą',
  'banded-clamshell': 'Muszla z gumą',
  'banded-figure-4-stretch': 'Rozciąganie w czwórkę z gumą',
  'banded-fire-hydrant': 'Hydrant z gumą',
  'banded-glute-bridge': 'Mostek pośladkowy z gumą',
  'banded-good-morning': 'Dzień dobry z gumą',
  'banded-hamstring-stretch': 'Rozciąganie dwugłowego uda z gumą',
  'banded-hip-thrust': 'Wypychanie bioder z gumą',
  'banded-it-band-stretch': 'Rozciąganie pasma biodrowo-piszczelowego z gumą',
  'banded-kneeling-hip-thrust': 'Wypychanie bioder klęcząc z gumą',
  'banded-lat-stretch': 'Rozciąganie najszerszego z gumą',
  'banded-lateral-walk': 'Chód bokiem z gumą',
  'banded-overhead-press': 'Wyciskanie nad głowę z gumą',
  'banded-pallof-press': 'Pallof press z gumą',
  'banded-push-up': 'Pompki z gumą',
  'banded-rear-delt-stretch': 'Rozciąganie tylnego naramiennego z gumą',
  'banded-romanian-deadlift': 'Martwy ciąg rumuński z gumą',
  'banded-seated-hip-abduction': 'Odwodzenie bioder siedząc z gumą',
  'banded-shoulder-stretch': 'Rozciąganie barku z gumą',
  'banded-squat': 'Przysiad z gumą',
  'banded-standing-curl': 'Uginanie nóg stojąc z gumą',
  'banded-standing-hip-abduction': 'Odwodzenie biodra stojąc z gumą',
  'banded-standing-hip-adduction': 'Przywodzenie biodra stojąc z gumą',
  'banded-standing-row': 'Wiosłowanie stojąc z gumą',
  'banded-sumo-walk': 'Chód sumo z gumą',
  'banded-terminal-knee-extension': 'Prostowanie kolana z gumą',
  'banded-triceps-stretch': 'Rozciąganie tricepsa z gumą',

  // Barbell / Sztanga
  'barbell-ab-rollout': 'Rolowanie brzuszków ze sztangą',
  'barbell-box-squat': 'Przysiad na skrzynię ze sztangą',
  'barbell-bulgarian-split-squat': 'Bułgarski przysiad ze sztangą',
  'barbell-calf-raise': 'Wspięcia na palce ze sztangą',
  'barbell-curl': 'Uginanie ramion ze sztangą',
  'barbell-front-raise': 'Unoszenie sztangi w przód',
  'barbell-glute-bridge': 'Mostek pośladkowy ze sztangą',
  'barbell-isometric-squat-hold': 'Przysiad izometryczny ze sztangą',
  'barbell-lunge': 'Wykroki ze sztangą',
  'barbell-overhead-extension': 'Prostowanie ramion ze sztangą nad głowę',
  'barbell-preacher-curl': 'Uginanie ramion na modlitewniku ze sztangą',
  'barbell-pullover': 'Pullover ze sztangą',
  'barbell-rear-delt-row': 'Wiosłowanie na tylne naramienne ze sztangą',
  'barbell-reverse-lunge': 'Wykroki wsteczne ze sztangą',
  'barbell-row': 'Wiosłowanie sztangą w opadzie',
  'barbell-wrist-curl': 'Uginanie nadgarstków ze sztangą',
  'barbell-zercher-hold': 'Zercher hold ze sztangą',
  'barbell-zercher-squat-hold': 'Przysiad Zerchera — trzymanie',

  // Battle ropes / Liny
  'battle-rope-double-slam': 'Podwójne uderzenie linami',
  'battle-ropes': 'Bicie linami treningowymi',

  // Bear
  'bear-crawl': 'Raczkowanie niedźwiedzia',
  'bear-plank-hold': 'Plank niedźwiedzia (trzymanie)',

  // Behind the back/neck
  'behind-the-back-barbell-shrug': 'Szragi ze sztangą za plecami',
  'behind-the-neck-lat-pulldown': 'Ściąganie drążka za głowę',
  'behind-the-neck-press': 'Wyciskanie sztangi zza głowy',
  'behind-the-neck-pull-ups': 'Podciąganie za głowę',

  // Bench stretches
  'bench-adductor-stretch': 'Rozciąganie przywodzicieli na ławce',
  'bench-ankle-stretch': 'Rozciąganie kostki na ławce',
  'bench-bulgarian-split-stretch': 'Rozciąganie bułgarskie na ławce',
  'bench-calf-stretch': 'Rozciąganie łydki na ławce',
  'bench-chest-stretch': 'Rozciąganie klatki na ławce',
  'bench-childs-pose': 'Pozycja dziecka na ławce',
  'bench-couch-stretch': 'Rozciąganie kanapy na ławce',
  'bench-decline-plank-hold': 'Plank ze spadkiem na ławce',
  'bench-dips': 'Dipy tyłem na ławce',
  'bench-figure-4-glute-stretch': 'Rozciąganie pośladków w czwórkę na ławce',
  'bench-hamstring-stretch': 'Rozciąganie dwugłowego uda na ławce',
  'bench-hollow-hold': 'Hollow hold na ławce',
  'bench-lat-stretch': 'Rozciąganie najszerszego na ławce',
  'bench-leg-pull-in': 'Przyciąganie kolan na ławce',
  'bench-press': 'Wyciskanie sztangi na ławce płaskiej',
  'bench-pull': 'Wiosłowanie leżąc na ławce',

  // Bent
  'bent-arm-barbell-pullover': 'Pullover ze sztangą na zgiętych ramionach',
  'bent-arm-ez-bar-pullover': 'Pullover z gryfem łamanym na zgiętych ramionach',
  'bent-knee-copenhagen-raises': 'Unoszenie kopenhaskie ze zgiętym kolanem',
  'bent-over-db-row': 'Wiosłowanie hantlami w opadzie',
  'bent-over-ez-bar-row': 'Wiosłowanie gryfem łamanym w opadzie',

  // Bicep
  'bicep-curl': 'Uginanie ramion z hantlami',
  'bicycle-crunch': 'Brzuszki rowerowe',

  // Bird dog
  'bird-dog': 'Pies-ptak',
  'bird-dog-hold': 'Pies-ptak (trzymanie)',

  // Boat / Bow
  'boat-pose': 'Pozycja łódki',
  'bow-pose': 'Pozycja łuku',

  // Bodyweight
  'bodyweight-calf-raise': 'Wspięcia na palce bez obciążenia',
  'bodyweight-good-morning': 'Dzień dobry bez obciążenia',
  'bodyweight-lateral-raise': 'Unoszenie ramion bokiem bez obciążenia',
  'bodyweight-overhead-press': 'Wyciskanie nad głowę bez obciążenia',
  'bodyweight-reverse-lunge': 'Wykroki wsteczne bez obciążenia',
  'bodyweight-squat': 'Przysiad bez obciążenia',

  // Box
  'box-jump': 'Wyskoki na skrzynię',
  'box-squat': 'Przysiad na skrzynię',

  // Bulgarian
  'bulgarian-split-squat': 'Bułgarski przysiad jednokrotny',

  // Burpees / Butterfly
  'burpees': 'Burpees',
  'butterfly-stretch': 'Rozciąganie motylkowe',

  // Cable / Wyciąg
  'cable-bent-over-row': 'Wiosłowanie na wyciągu w opadzie',
  'cable-chest-press': 'Wyciskanie na wyciągu',
  'cable-crunch': 'Brzuszki na wyciągu',
  'cable-curl': 'Uginanie ramion na wyciągu',
  'cable-external-rotation': 'Rotacja zewnętrzna na wyciągu',
  'cable-fly': 'Rozpiętki na wyciągu',
  'cable-front-raise': 'Unoszenie w przód na wyciągu',
  'cable-hammer-curl': 'Uginanie ramion młotkiem na wyciągu',
  'cable-kickback': 'Odwodzenie nogi na wyciągu (pośladki)',
  'cable-lateral-raise': 'Unoszenie ramion bokiem na wyciągu',
  'cable-overhead-tricep-extension': 'Prostowanie ramion nad głowę na wyciągu',
  'cable-pallof-press': 'Pallof press na wyciągu',
  'cable-pull-through': 'Przeciągnięcie na wyciągu',
  'cable-reverse-fly': 'Odwrotne rozpiętki na wyciągu',
  'cable-tricep-kickback': 'Prostowanie ramion w tył na wyciągu',
  'cable-upright-row': 'Wiosłowanie pionowe na wyciągu',
  'cable-wrist-curl': 'Uginanie nadgarstków na wyciągu',

  // Calf / Łydki
  'calf-raise-hold': 'Wspięcie na palce (trzymanie)',

  // Poses - joga
  'camel-pose': 'Pozycja wielbłąda',
  'chair-pose': 'Pozycja krzesła',
  'childs-pose': 'Pozycja dziecka',
  'cobra-stretch': 'Pozycja kobry',
  'cow-face-pose': 'Pozycja krowiej twarzy',
  'crescent-lunge': 'Wykrok w półksiężycu',
  'crow-pose': 'Pozycja wrony',
  'dancer-pose': 'Pozycja tancerza',
  'dolphin-pose': 'Pozycja delfina',
  'downward-dog': 'Pies z głową w dół',
  'eagle-pose': 'Pozycja orła',
  'easy-pose': 'Pozycja łatwa (sukhasana)',
  'extended-side-angle': 'Rozszerzony kąt boczny',
  'fish-pose': 'Pozycja ryby',
  'garland-pose': 'Pozycja girlandy (malasana)',
  'half-moon-pose': 'Pozycja półksiężyca',
  'happy-baby': 'Pozycja szczęśliwego dziecka',
  'head-to-knee-pose': 'Głowa do kolana',
  'hero-pose': 'Pozycja bohatera',
  'legs-up-the-wall': 'Nogi na ścianę',
  'locust-pose': 'Pozycja szarańczy',
  'mountain-pose': 'Pozycja góry (tadasana)',
  'plow-pose': 'Pozycja pługa',
  'puppy-pose': 'Pozycja szczeniaka',
  'pyramid-pose': 'Pozycja piramidy',
  'reclined-butterfly': 'Leżący motyl',
  'revolved-chair-pose': 'Skręcona pozycja krzesła',
  'revolved-crescent-lunge': 'Skręcony wykrok w półksiężycu',
  'savasana': 'Shavasana (pozycja trupa)',
  'sphinx-pose': 'Pozycja sfinksa',
  'supported-shoulderstand': 'Podpierana świeca',
  'tree-pose': 'Pozycja drzewa',
  'triangle-pose': 'Pozycja trójkąta',
  'upward-dog': 'Pies z głową w górę',
  'warrior-one': 'Wojownik I',
  'warrior-two': 'Wojownik II',
  'warrior-three': 'Wojownik III',

  // Captain's chair
  'captains-chair-knee-raise': 'Unoszenie kolan na poręczach',
  'captains-chair-leg-raise': 'Unoszenie nóg na poręczach',

  // Cat
  'cat-cow': 'Kot-krowa',
  'cat-stretch': 'Rozciąganie kota',

  // Cheat curl
  'cheat-curl': 'Uginanie ramion z oszustwem',

  // Chest
  'chest-press-machine': 'Wyciskanie na maszynie',
  'chest-supported-db-row': 'Wiosłowanie hantlami z podparciem klatki',
  'chest-supported-dumbbell-shrug': 'Szragi hantlami z podparciem klatki',
  'chest-supported-kettlebell-row': 'Wiosłowanie kettlebell z podparciem klatki',
  'chest-supported-machine-row': 'Wiosłowanie na maszynie z podparciem klatki',
  'chest-supported-smith-machine-row': 'Wiosłowanie na suwnicy z podparciem klatki',

  // Chin
  'chin-tuck-hold': 'Cofanie brody (trzymanie)',
  'chin-ups': 'Podciąganie podchwytem',

  // Clamshell
  'clamshells': 'Muszla',
  'clamshells-hold': 'Muszla (trzymanie)',

  // Clap
  'clap-push-ups': 'Pompki z klaśnięciem',

  // Clean
  'clean': 'Rwanie na klatkę',
  'clean-and-jerk': 'Podrzut',

  // Close grip
  'close-grip-barbell-curl': 'Uginanie ramion wąskim chwytem ze sztangą',
  'close-grip-bench-press': 'Wyciskanie wąskim chwytem na ławce',
  'close-grip-db-bench-press': 'Wyciskanie hantli wąskim chwytem',
  'close-grip-ez-bar-bench-press': 'Wyciskanie gryfem łamanym wąskim chwytem',
  'close-grip-ez-bar-curl': 'Uginanie ramion gryfem łamanym wąskim chwytem',
  'close-grip-incline-bench': 'Wyciskanie wąskim chwytem na ławce skośnej',
  'close-grip-lat-pulldown': 'Ściąganie drążka wąskim chwytem',
  'close-grip-pull-ups': 'Podciąganie wąskim chwytem',
  'close-grip-push-ups': 'Pompki wąskim chwytem',
  'close-stance-leg-press': 'Prasa do nóg w wąskim rozstawie',

  // Cocoons
  'cocoons': 'Kokony',

  // Commando
  'commando-pull-up': 'Podciąganie komandoskie',

  // Concentration
  'concentration-curl': 'Uginanie ramion w koncentracji',

  // Copenhagen
  'copenhagen-plank': 'Plank kopenhaski',
  'copenhagen-plank-raises': 'Unoszenie w planku kopenhaskim',

  // Cossack
  'cossack-squat': 'Przysiad kozacki',

  // Crab
  'crab-dips': 'Dipy w pozycji kraba',

  // Cross body
  'cross-body-crunch': 'Brzuszki skośne',
  'cross-body-hammer-curl': 'Uginanie młotkowe krzyżowe',
  'cross-body-shoulder-stretch': 'Rozciąganie barku w poprzek',

  // Crunch
  'crunches': 'Brzuszki',

  // Cycling
  'cycling': 'Jazda na rowerze',

  // DB / Dumbbell / Hantle
  'db-bench-press': 'Wyciskanie hantli na ławce płaskiej',
  'db-fly': 'Rozpiętki z hantlami',
  'db-goblet-squat': 'Przysiad goblet z hantlą',
  'db-kickstand-deadlift': 'Martwy ciąg kickstand z hantlą',
  'db-lunge': 'Wykroki z hantlami',
  'db-overhead-carry': 'Chodzenie z hantlą nad głową',
  'db-preacher-curl': 'Uginanie ramion na modlitewniku z hantlą',
  'db-pullover': 'Pullover z hantlą',
  'db-reverse-curl': 'Uginanie ramion odwrotnym chwytem z hantlą',
  'db-reverse-wrist-curl': 'Odwrotne uginanie nadgarstków z hantlą',
  'db-shrug': 'Szragi z hantlami',
  'db-skull-crusher': 'Skull crusher z hantlami',
  'db-somersault-squat': 'Przysiad salto z hantlą',
  'db-squat': 'Przysiad z hantlami',
  'db-step-up-to-balance': 'Wejście na stopień z hantlami (z balansem)',
  'db-sumo-squat': 'Przysiad sumo z hantlą',
  'db-svend-press': 'Svend press z hantlą',

  // Dead bug / Dead hang
  'dead-bug': 'Martwy robak',
  'dead-bug-hold': 'Martwy robak (trzymanie)',
  'dead-hang': 'Zwis martwy',

  // Deadlift
  'deadlift': 'Martwy ciąg ze sztangą',

  // Decline
  'decline-bench-press': 'Wyciskanie na ławce ze spadkiem',
  'decline-bench-press-barbell': 'Wyciskanie sztangi na ławce ze spadkiem',
  'decline-bench-press-ez-bar': 'Wyciskanie gryfem łamanym na ławce ze spadkiem',
  'decline-crunch': 'Brzuszki na ławce ze spadkiem',
  'decline-db-fly': 'Rozpiętki z hantlami na ławce ze spadkiem',
  'decline-push-up': 'Pompki ze spadkiem',

  // Deep / Deficit
  'deep-squat-hold': 'Głęboki przysiad (trzymanie)',
  'deficit-deadlift': 'Martwy ciąg z deficytu',
  'deficit-push-ups': 'Pompki z deficytu',

  // Diamond
  'diamond-push-ups': 'Pompki diamentowe',

  // Dips
  'dips': 'Dipy na poręczach',

  // Donkey
  'donkey-calf-raise': 'Wspięcia na palce w pozycji osła',

  // Doorway
  'doorway-chest-stretch': 'Rozciąganie klatki w drzwiach',

  // Double DB
  'double-db-kickstand-deadlift': 'Podwójny martwy ciąg kickstand z hantlami',
  'double-db-overhead-carry': 'Chodzenie z dwoma hantlami nad głową',

  // Double kettlebell
  'double-kettlebell-bicep-curl': 'Uginanie ramion z dwoma kettlebellami',
  'double-kettlebell-clean': 'Rwanie na klatkę z dwoma kettlebellami',
  'double-kettlebell-clean-and-press': 'Rwanie i wyciskanie z dwoma kettlebellami',
  'double-kettlebell-dead-clean': 'Martwe rwanie z dwoma kettlebellami',
  'double-kettlebell-dead-split-snatch': 'Martwy split snatch z dwoma kettlebellami',
  'double-kettlebell-jerk': 'Jerk z dwoma kettlebellami',
  'double-kettlebell-overhead-carry': 'Chodzenie z dwoma kettlebellami nad głową',
  'double-kettlebell-overhead-press': 'Wyciskanie nad głowę z dwoma kettlebellami',
  'double-kettlebell-push-press': 'Push press z dwoma kettlebellami',
  'double-kettlebell-rear-delt-row': 'Wiosłowanie na tylne naramienne z dwoma kettlebellami',
  'double-kettlebell-row': 'Wiosłowanie z dwoma kettlebellami',
  'double-kettlebell-split-jerk': 'Split jerk z dwoma kettlebellami',
  'double-kettlebell-swing-snatch': 'Swing snatch z dwoma kettlebellami',

  // Downward dog variants
  'downward-dog-knee-tuck': 'Pies w dół — kolano do klatki',
  'downward-dog-pedal': 'Pies w dół — pedałowanie',
  'downward-dog-to-knee-drive': 'Pies w dół do przyciągnięcia kolana',
  'downward-dog-to-low-lunge': 'Pies w dół do niskiego wykroku',
  'downward-dog-to-plank': 'Pies w dół do planku',
  'downward-dog-to-upward-dog': 'Pies w dół do psa w górę',

  // Drag / Dragon
  'drag-curl': 'Uginanie ramion drag curl',
  'dragon-flag': 'Flaga smoka',

  // Dumbbell
  'dumbbell-bench-pull': 'Wiosłowanie leżąc na ławce z hantlami',
  'dumbbell-calf-raise': 'Wspięcia na palce z hantlami',
  'dumbbell-clean-and-press': 'Rwanie i wyciskanie z hantlami',
  'dumbbell-curl-and-press': 'Uginanie i wyciskanie z hantlami',
  'dumbbell-deadlift': 'Martwy ciąg z hantlami',
  'dumbbell-face-pull': 'Face pull z hantlami',
  'dumbbell-farmers-walk': 'Spacer farmera z hantlami',
  'dumbbell-floor-press': 'Wyciskanie hantli z podłogi',
  'dumbbell-front-raise': 'Unoszenie hantli w przód',
  'dumbbell-front-squat': 'Przysiad przedni z hantlami',
  'dumbbell-hip-thrust': 'Wypychanie bioder z hantlą',
  'dumbbell-pistol-squat': 'Przysiad pistoletowy z hantlą',
  'dumbbell-push-press': 'Push press z hantlami',
  'dumbbell-reverse-fly': 'Wznosy hantli w opadzie (odwrotne rozpiętki)',
  'dumbbell-romanian-deadlift': 'Martwy ciąg rumuński z hantlami',
  'dumbbell-shoulder-press': 'Wyciskanie hantli nad głowę',
  'dumbbell-side-bend': 'Skłony boczne z hantlą',
  'dumbbell-snatch': 'Rwanie hantli',
  'dumbbell-split-squat': 'Przysiad w rozkroku z hantlami',
  'dumbbell-tricep-extension': 'Prostowanie ramion z hantlą (triceps)',
  'dumbbell-upright-row': 'Wiosłowanie pionowe z hantlami',
  'dumbbell-windmill': 'Wiatrak z hantlą',
  'dumbbell-wrist-curl': 'Uginanie nadgarstków z hantlą',

  // Elliptical
  'elliptical-trainer': 'Orbitrek',

  // EZ-Bar / Gryf łamany
  'ez-bar-bench-press': 'Wyciskanie gryfem łamanym na ławce',
  'ez-bar-curl': 'Uginanie ramion gryfem łamanym',
  'ez-bar-front-raise': 'Unoszenie gryfu łamanego w przód',
  'ez-bar-lying-tricep-extension': 'Wyciskanie francuskie gryfem łamanym leżąc',
  'ez-bar-overhead-extension': 'Prostowanie ramion gryfem łamanym nad głowę',
  'ez-bar-pullover': 'Pullover z gryfem łamanym',
  'ez-bar-reverse-curl': 'Uginanie ramion gryfem łamanym odwrotnym chwytem',
  'ez-bar-reverse-grip-row': 'Wiosłowanie gryfem łamanym podchwytem',
  'ez-bar-romanian-deadlift': 'Martwy ciąg rumuński z gryfem łamanym',
  'ez-bar-shrug': 'Szragi z gryfem łamanym',
  'ez-bar-spider-curl': 'Spider curl z gryfem łamanym',
  'ez-bar-upright-row': 'Wiosłowanie pionowe gryfem łamanym',
  'ez-bar-wrist-curl': 'Uginanie nadgarstków gryfem łamanym',

  // Face pull
  'face-pull': 'Face pull na wyciągu',

  // Fire hydrant
  'fire-hydrant': 'Hydrant (odwodzenie nogi na czworakach)',

  // Flexed arm hang
  'flexed-arm-hang': 'Zwis na zgiętych ramionach',

  // Floor
  'floor-ez-bar-press': 'Wyciskanie gryfem łamanym z podłogi',
  'floor-kettlebell-pullover': 'Pullover z kettlebellem z podłogi',
  'floor-press': 'Wyciskanie z podłogi',

  // Flutter
  'flutter-kicks': 'Nożyczki (flutter kicks)',

  // Frog
  'frog-stretch': 'Rozciąganie żabki',

  // Front
  'front-lever': 'Front lever (dźwignia przednia)',
  'front-squat': 'Przysiad przedni ze sztangą',

  // Glute
  'glute-bridge': 'Mostek pośladkowy',
  'glute-bridge-hold': 'Mostek pośladkowy (trzymanie)',
  'glute-kickback': 'Odwodzenie nogi w tył (pośladki)',
  'glute-kickback-hold': 'Odwodzenie nogi w tył (trzymanie)',

  // Goblet
  'goblet-squat': 'Przysiad goblet',

  // Good morning
  'good-morning': 'Skłon ze sztangą (dzień dobry)',

  // Hack squat
  'hack-squat': 'Hack squat (przysiad na suwnicy)',
  'hack-squat-calf-raise': 'Wspięcia na palce na hack squacie',

  // Half kneeling
  'half-kneeling-hip-flexor-rock': 'Kołysanie w klęku jednonóż (zginacze bioder)',

  // Hammer curl
  'hammer-curl': 'Uginanie ramion młotkiem z hantlami',

  // Handstand
  'handstand-hold': 'Stanie na rękach (trzymanie)',
  'handstand-push-ups': 'Pompki w staniu na rękach',

  // Hang
  'hang-clean': 'Hang clean (rwanie z zawieszenia)',
  'hang-power-clean': 'Hang power clean',
  'hang-snatch': 'Rwanie z zawieszenia',

  // Hanging
  'hanging-knee-raise': 'Unoszenie kolan w zwisie',
  'hanging-l-sit': 'L-sit w zwisie',
  'hanging-leg-raise': 'Unoszenie nóg w zwisie',
  'hanging-pike': 'Pike w zwisie',
  'hanging-tuck-hold': 'Tuck hold w zwisie',

  // Heel
  'heel-elevated-squat': 'Przysiad z uniesionymi piętami',
  'heel-flicks': 'Podbiegi (pięta do pośladka)',
  'heel-to-toe-walk': 'Chód pięta-palce',
  'heel-touches': 'Dotykanie pięt (brzuszki)',

  // Hex bar
  'hex-bar-deadlift': 'Martwy ciąg z gryfem hex',

  // High
  'high-foot-leg-press': 'Prasa do nóg z wysoko postawionymi stopami',
  'high-knees': 'Kolana w górę (high knees)',
  'high-plank': 'Plank na prostych rękach',

  // Hip
  'hip-abduction': 'Odwodzenie bioder na maszynie',
  'hip-adduction': 'Przywodzenie bioder na maszynie',
  'hip-thrust': 'Wypychanie bioder ze sztangą (hip thrust)',

  // Hollow body
  'hollow-body-hold': 'Hollow body hold (wydrążone ciało)',

  // Horizontal leg press
  'horizontal-leg-press': 'Pozioma prasa do nóg',

  // Human flag
  'human-flag': 'Ludzka flaga',

  // Hyperextension
  'hyperextension-hold-bench': 'Hyperextensja na ławce (trzymanie)',

  // Inchworm
  'inchworm': 'Dżdżownica (inchworm)',

  // Incline
  'incline-bench-ez-bar-press': 'Wyciskanie gryfem łamanym na ławce skośnej',
  'incline-bench-press': 'Wyciskanie sztangi na ławce skośnej',
  'incline-db-curl': 'Uginanie ramion na ławce skośnej z hantlami',
  'incline-db-press': 'Wyciskanie hantli na ławce skośnej',
  'incline-dumbbell-fly': 'Rozpiętki na ławce skośnej z hantlami',
  'incline-hammer-curl': 'Uginanie młotkowe na ławce skośnej',
  'incline-plank-hold': 'Plank na wzniesieniu',
  'incline-push-ups': 'Pompki na wzniesieniu',
  'incline-treadmill-walk': 'Marsz pod górę na bieżni',

  // Inverted row
  'inverted-row': 'Wiosłowanie odwrócone (na drążku)',

  // Isometric
  'isometric-neck-side': 'Izometryczny skłon boczny szyi',
  'isometric-split-squat': 'Izometryczny przysiad w rozkroku',

  // Jackknife
  'jackknife-sit-up': 'Scyzoryk (jackknife)',

  // Jefferson curl
  'jefferson-curl': 'Skłon Jeffersona',

  // Jump
  'jump-rope': 'Skakanka',
  'jump-squat': 'Przysiad z wyskokiem',
  'jumping-jacks': 'Pajacyki',

  // Kettlebell
  'kb-step-up-to-balance': 'Wejście na stopień z kettlebellem (z balansem)',
  'kettlebell-bottoms-up-hold': 'Kettlebell dnem do góry (trzymanie)',
  'kettlebell-bulgarian-split-squat': 'Bułgarski przysiad z kettlebellem',
  'kettlebell-close-grip-floor-press': 'Wyciskanie z podłogi wąskim chwytem z kettlebellem',
  'kettlebell-concentration-curl': 'Uginanie w koncentracji z kettlebellem',
  'kettlebell-curl': 'Uginanie ramion z kettlebellem',
  'kettlebell-curl-iso-hold': 'Uginanie ramion z kettlebellem (izometryczne)',
  'kettlebell-deadlift': 'Martwy ciąg z kettlebellem',
  'kettlebell-farmers-walk': 'Spacer farmera z kettlebellami',
  'kettlebell-floor-press': 'Wyciskanie z podłogi z kettlebellem',
  'kettlebell-goblet-lunge': 'Wykrok goblet z kettlebellem',
  'kettlebell-halo': 'Halo z kettlebellem',
  'kettlebell-hammer-curl': 'Uginanie młotkowe z kettlebellem',
  'kettlebell-hip-thrust': 'Wypychanie bioder z kettlebellem',
  'kettlebell-kickstand-deadlift': 'Martwy ciąg kickstand z kettlebellem',
  'kettlebell-lunge-press': 'Wykrok z wyciskaniem kettlebella',
  'kettlebell-offset-reverse-lunge-and-press': 'Wykrok wsteczny z wyciskaniem kettlebella',
  'kettlebell-overhead-carry': 'Chodzenie z kettlebellem nad głową',
  'kettlebell-overhead-hold': 'Kettlebell nad głową (trzymanie)',
  'kettlebell-overhead-tricep-extension': 'Prostowanie ramion z kettlebellem nad głowę',
  'kettlebell-pistol-squat': 'Przysiad pistoletowy z kettlebellem',
  'kettlebell-pullover': 'Pullover z kettlebellem',
  'kettlebell-rack-hold': 'Kettlebell w pozycji rack (trzymanie)',
  'kettlebell-reverse-lunge': 'Wykrok wsteczny z kettlebellem',
  'kettlebell-reverse-wrist-curl': 'Odwrotne uginanie nadgarstków z kettlebellem',
  'kettlebell-rotational-lunge': 'Wykrok rotacyjny z kettlebellem',
  'kettlebell-russian-twist': 'Russian twist z kettlebellem',
  'kettlebell-shrug': 'Szragi z kettlebellem',
  'kettlebell-single-leg-deadlift': 'Martwy ciąg na jednej nodze z kettlebellem',
  'kettlebell-skull-crusher': 'Skull crusher z kettlebellem',
  'kettlebell-squat': 'Przysiad z kettlebellem',
  'kettlebell-sumo-deadlift': 'Martwy ciąg sumo z kettlebellem',
  'kettlebell-sumo-high-pull': 'Sumo high pull z kettlebellem',
  'kettlebell-svend-press': 'Svend press z kettlebellem',
  'kettlebell-swing': 'Swing z kettlebellem',
  'kettlebell-swing-clean': 'Swing clean z kettlebellem',
  'kettlebell-tibialis-raise': 'Unoszenie piszczela z kettlebellem',
  'kettlebell-turkish-get-ups': 'Turkish get-up z kettlebellem',
  'kettlebell-windmills': 'Wiatrak z kettlebellem',
  'kettlebell-wrist-curl': 'Uginanie nadgarstków z kettlebellem',

  // Knee
  'knee-push-ups': 'Pompki na kolanach',
  'knee-to-chest-stretch': 'Kolano do klatki (rozciąganie)',

  // Kneeling
  'kneeling-cable-row': 'Wiosłowanie na wyciągu klęcząc',
  'kneeling-hip-flexor-stretch': 'Rozciąganie zginaczy bioder w klęku',
  'kneeling-wrist-stretch': 'Rozciąganie nadgarstków w klęku',

  // L-sit
  'l-sit': 'L-sit',

  // Landmine
  'landmine-press': 'Wyciskanie na landmine',
  'landmine-single-arm-overhead-hold': 'Trzymanie landmine jedną ręką nad głową',

  // Lat pulldown
  'lat-pulldown': 'Ściąganie drążka wyciągu górnego',

  // Lateral
  'lateral-leg-swing': 'Wymach nogi bokiem',
  'lateral-raise': 'Unoszenie hantli bokiem',

  // Lean back
  'lean-back-90-90-hold': 'Pozycja 90/90 z odchyleniem',

  // Leg
  'leg-curl': 'Uginanie nóg leżąc',
  'leg-extension': 'Prostowanie nóg na maszynie',
  'leg-press': 'Prasa do nóg',
  'leg-swing-front-to-back': 'Wymach nogi przód-tył',

  // Lizard
  'lizard-stretch': 'Rozciąganie jaszczurki',

  // Low lunge
  'low-lunge': 'Niski wykrok',
  'low-lunge-to-half-split': 'Niski wykrok do półszpagatu',

  // Lunge
  'lunge': 'Wykrok',

  // Lying
  'lying-leg-raise': 'Unoszenie nóg leżąc',
  'lying-quad-stretch': 'Rozciąganie czworogłowego leżąc',
  'lying-tricep-extension': 'Wyciskanie francuskie leżąc',

  // Machine
  'machine-back-extension': 'Hyperextensja na maszynie',
  'machine-bicep-curl': 'Uginanie ramion na maszynie',
  'machine-calf-raise': 'Wspięcia na palce na maszynie',
  'machine-chest-fly': 'Rozpiętki na maszynie',
  'machine-preacher-curl': 'Uginanie na modlitewniku (maszyna)',
  'machine-reverse-fly': 'Odwrotne rozpiętki na maszynie',
  'machine-seated-crunch': 'Brzuszki na maszynie siedząc',
  'machine-shoulder-press': 'Wyciskanie na maszynie (barki)',
  'machine-triceps-extension': 'Prostowanie ramion na maszynie (triceps)',

  // Medicine ball
  'medicine-ball-side-throw': 'Rzut piłką lekarską bokiem',
  'medicine-ball-slam': 'Rzut piłką lekarską o podłogę',

  // Mountain climbers
  'mountain-climbers': 'Wspinacz (mountain climbers)',

  // Muscle
  'muscle-snatch': 'Rwanie siłowe',
  'muscle-ups': 'Muscle-up',

  // Neck
  'neck-side-stretch': 'Rozciąganie boczne szyi',

  // Negative
  'negative-pull-ups': 'Podciąganie negatywne',

  // Neutral grip
  'neutral-grip-pull-ups': 'Podciąganie chwytem neutralnym',

  // Nordic
  'nordic-hamstring-curl': 'Nordyckie uginanie nóg',

  // OHP
  'ohp': 'Wyciskanie sztangi nad głowę (OHP)',

  // One arm dumbbell
  'one-arm-dumbbell-preacher-curl': 'Uginanie jedną ręką na modlitewniku z hantlą',
  'one-arm-dumbbell-push-press': 'Push press jedną ręką z hantlą',
  'one-arm-dumbbell-shoulder-press': 'Wyciskanie jedną ręką nad głowę z hantlą',
  'one-arm-dumbbell-swing': 'Swing jedną ręką z hantlą',

  // One arm kettlebell
  'one-arm-kettlebell-bicep-curl': 'Uginanie jedną ręką z kettlebellem',
  'one-arm-kettlebell-bottoms-up-press': 'Wyciskanie kettlebella dnem do góry jedną ręką',
  'one-arm-kettlebell-floor-glute-bridge-press': 'Mostek z wyciskaniem kettlebella z podłogi',
  'one-arm-kettlebell-floor-press': 'Wyciskanie z podłogi jedną ręką z kettlebellem',
  'one-arm-kettlebell-front-squat': 'Przysiad przedni jedną ręką z kettlebellem',
  'one-arm-kettlebell-push-press': 'Push press jedną ręką z kettlebellem',
  'one-arm-kettlebell-row': 'Wiosłowanie jedną ręką z kettlebellem',
  'one-arm-kettlebell-shoulder-press': 'Wyciskanie jedną ręką nad głowę z kettlebellem',
  'one-arm-kettlebell-swing': 'Swing jedną ręką z kettlebellem',
  'one-arm-kettlebell-tricep-kickback': 'Prostowanie ramienia z kettlebellem w tył',

  // One arm other
  'one-arm-landmine-press': 'Wyciskanie landmine jedną ręką',
  'one-arm-lat-pulldown': 'Ściąganie drążka jedną ręką',
  'one-arm-seated-cable-row': 'Wiosłowanie na wyciągu jedną ręką',
  'one-arm-single-leg-dumbbell-romanian-deadlift': 'Martwy ciąg rumuński na jednej nodze z hantlą jedną ręką',
  'one-arm-single-leg-kettlebell-romanian-deadlift': 'Martwy ciąg rumuński na jednej nodze z kettlebellem',

  // Overhead
  'overhead-squat': 'Przysiad nad głową',
  'overhead-tricep-extension': 'Prostowanie ramion nad głowę',
  'overhead-triceps-stretch': 'Rozciąganie tricepsa nad głową',

  // Pause
  'pause-deadlift': 'Martwy ciąg z pauzą',
  'pause-pull-up': 'Podciąganie z pauzą',
  'pause-squat': 'Przysiad z pauzą',
  'paused-bench-press': 'Wyciskanie na ławce z pauzą',
  'paused-incline-bench-press': 'Wyciskanie na ławce skośnej z pauzą',
  'paused-ohp': 'Wyciskanie nad głowę z pauzą',

  // Pec deck
  'pec-deck': 'Pec deck (rozpiętki na maszynie)',

  // Pendlay
  'pendlay-row': 'Wiosłowanie Pendlaya',

  // Pigeon
  'pigeon-stretch': 'Rozciąganie gołębia',

  // Pike
  'pike-push-ups': 'Pompki pike',

  // Pilates
  'pilates-kneeling-side-kick': 'Pilates — kopnięcie boczne klęcząc',
  'pilates-leg-pull-back': 'Pilates — przyciąganie nogi w tył',
  'pilates-leg-pull-front': 'Pilates — przyciąganie nogi w przód',
  'pilates-roll-down': 'Pilates — zwijanie w dół',
  'pilates-roll-over': 'Pilates — przetoczenie',
  'pilates-saw': 'Pilates — piła',
  'pilates-side-bend': 'Pilates — skłon boczny',
  'pilates-spine-stretch-forward': 'Pilates — rozciąganie kręgosłupa w przód',
  'pilates-spine-twist': 'Pilates — skręt kręgosłupa',

  // Pistol
  'pistol-squat': 'Przysiad pistoletowy',

  // Planche
  'planche': 'Planche (dźwignia pozioma)',
  'planche-lean-floor': 'Planche lean (pochylenie)',

  // Plank
  'plank': 'Plank (deska)',
  'plank-knee-tuck': 'Plank z przyciągnięciem kolana',

  // Plate loaded
  'plate-loaded-donkey-calf-raise': 'Wspięcia na palce typu osioł z obciążeniem',
  'plate-loaded-glute-drive': 'Wypychanie bioder na maszynie z obciążeniem',
  'plate-loaded-lateral-raise': 'Unoszenie ramion bokiem na maszynie z obciążeniem',
  'plate-loaded-seated-dip-machine': 'Dipy na maszynie z obciążeniem',
  'plate-loaded-shrug': 'Szragi na maszynie z obciążeniem',
  'plate-pinch': 'Ściskanie talerza (siła chwytu)',
  'plate-pullover': 'Pullover z talerzem',

  // Plyo
  'plyo-lunge': 'Wykroki plyometryczne',
  'plyo-push-up': 'Pompki plyometryczne',

  // Preacher curl
  'preacher-curl': 'Uginanie ramion na modlitewniku',
  'preacher-hammer-curl': 'Uginanie młotkowe na modlitewniku',

  // Pseudo planche
  'pseudo-planche-push-ups': 'Pompki pseudo planche',

  // Pull-up
  'pull-up': 'Podciąganie na drążku',

  // Push
  'push-jerk': 'Push jerk',
  'push-press': 'Push press ze sztangą',
  'push-up': 'Pompki',

  // Rack pull
  'rack-pull': 'Martwy ciąg ze stojaków (rack pull)',

  // Rear delt
  'rear-delt-fly': 'Wznosy na tylne naramienne',

  // Renegade
  'renegade-row': 'Wiosłowanie renegade',

  // Reverse
  'reverse-crunches': 'Odwrotne brzuszki',
  'reverse-curl': 'Uginanie ramion odwrotnym chwytem',
  'reverse-grip-bent-over-row': 'Wiosłowanie podchwytem w opadzie',
  'reverse-grip-lat-pulldown': 'Ściąganie drążka podchwytem',
  'reverse-lunge': 'Wykrok wsteczny',
  'reverse-nordic-curl': 'Odwrotne uginanie nordyckie',
  'reverse-plank': 'Odwrotny plank',
  'reverse-plank-dips': 'Dipy w odwrotnym planku',
  'reverse-tabletop-hip-pulses': 'Odwrotny stołek — pulsacje bioder',
  'reverse-tabletop-hold': 'Odwrotny stołek (trzymanie)',

  // Ring
  'ring-dead-hang': 'Zwis na kółkach',
  'ring-dips': 'Dipy na kółkach',
  'ring-face-pull': 'Face pull na kółkach',
  'ring-l-sit': 'L-sit na kółkach',
  'ring-muscle-up': 'Muscle-up na kółkach',
  'ring-plank': 'Plank na kółkach',
  'ring-push-up': 'Pompki na kółkach',
  'ring-row': 'Wiosłowanie na kółkach',
  'ring-support-hold': 'Podpora na kółkach (trzymanie)',
  'rings-inverted-row': 'Wiosłowanie odwrócone na kółkach',

  // Romanian deadlift
  'romanian-deadlift': 'Martwy ciąg rumuński',

  // Rope
  'rope-climb': 'Wspinanie po linie',

  // Rowing machine
  'rowing-machine': 'Wioślarze (maszyna)',

  // Running
  'running': 'Bieganie',

  // Russian twist
  'russian-twist': 'Russian twist (skręty tułowia)',

  // Sandbag
  'sandbag-carry': 'Noszenie worka z piaskiem',

  // Scapular
  'scapular-pull-ups': 'Podciąganie łopatkowe',

  // Scissor
  'scissor-kicks': 'Nożyczki',

  // Seated
  'seated-barbell-overhead-press': 'Wyciskanie sztangi nad głowę siedząc',
  'seated-cable-row': 'Wiosłowanie na wyciągu dolnym siedząc',
  'seated-calf-raise': 'Wspięcia na palce siedząc',
  'seated-db-press': 'Wyciskanie hantli nad głowę siedząc',
  'seated-dip-machine': 'Dipy na maszynie siedząc',
  'seated-dumbbell-curl': 'Uginanie ramion z hantlami siedząc',
  'seated-dumbbell-lateral-raise': 'Unoszenie hantli bokiem siedząc',
  'seated-dumbbell-tricep-extension': 'Prostowanie ramion z hantlą nad głową siedząc',
  'seated-forward-fold': 'Skłon w przód siedząc',
  'seated-leg-curl': 'Uginanie nóg siedząc na maszynie',
  'seated-smith-machine-shoulder-press': 'Wyciskanie na suwnicy siedząc (barki)',
  'seated-spinal-twist': 'Skręt kręgosłupa siedząc',
  'seated-straddle-stretch': 'Rozciąganie w rozkroku siedząc',

  // Shrimp squat
  'shrimp-squat': 'Przysiad krewetka',

  // Shrug
  'shrug': 'Szragi ze sztangą',

  // Side
  'side-lunge': 'Wykrok boczny',
  'side-lying-hip-abduction': 'Odwodzenie biodra leżąc bokiem',
  'side-lying-hip-abduction-hold': 'Odwodzenie biodra leżąc bokiem (trzymanie)',
  'side-lying-hip-adduction': 'Przywodzenie biodra leżąc bokiem',
  'side-lying-hip-adduction-hold': 'Przywodzenie biodra leżąc bokiem (trzymanie)',
  'side-lying-lateral-raise': 'Unoszenie ramion leżąc bokiem',
  'side-plank': 'Plank boczny',
  'side-plank-leg-lift': 'Plank boczny z unoszeniem nogi',
  'side-plank-leg-lift-hold': 'Plank boczny z uniesioną nogą (trzymanie)',

  // Single arm
  'single-arm-chest-supported-dumbbell-row': 'Wiosłowanie jedną ręką z hantlą (podparta klatka)',
  'single-arm-db-row': 'Wiosłowanie jedną ręką z hantlą',
  'single-arm-dumbbell-bench-press': 'Wyciskanie jedną ręką z hantlą na ławce',
  'single-arm-dumbbell-overhead-tricep-extension': 'Prostowanie ramienia z hantlą nad głowę jedną ręką',
  'single-arm-hammer-curl': 'Uginanie młotkowe jedną ręką',
  'single-arm-machine-shoulder-press': 'Wyciskanie na maszynie jedną ręką',
  'single-arm-plank': 'Plank na jednej ręce',
  'single-arm-plate-loaded-lateral-raise': 'Unoszenie bokiem jedną ręką na maszynie',
  'single-arm-tricep-pushdown': 'Prostowanie ramienia na wyciągu jedną ręką',

  // Single DB
  'single-db-svend-press': 'Svend press z jedną hantlą',

  // Single leg
  'single-leg-box-squat': 'Przysiad na skrzynię na jednej nodze',
  'single-leg-calf-raise': 'Wspięcie na palce na jednej nodze',
  'single-leg-extension': 'Prostowanie nogi na maszynie (jednonóż)',
  'single-leg-glute-bridge': 'Mostek pośladkowy na jednej nodze',
  'single-leg-glute-bridge-hold': 'Mostek pośladkowy na jednej nodze (trzymanie)',
  'single-leg-hip-thrust': 'Wypychanie bioder na jednej nodze',
  'single-leg-hip-thrust-hold': 'Wypychanie bioder na jednej nodze (trzymanie)',
  'single-leg-lying-leg-curl': 'Uginanie nogi leżąc (jednonóż)',
  'single-leg-press': 'Prasa do nóg jedną nogą',
  'single-leg-rdl-hold': 'Martwy ciąg rumuński na jednej nodze (trzymanie)',
  'single-leg-romanian-deadlift': 'Martwy ciąg rumuński na jednej nodze',

  // Sissy squat
  'sissy-squat': 'Sissy squat',

  // Sit-ups
  'sit-ups': 'Brzuszki (sit-ups)',

  // Six inch
  'six-inch-hold': 'Trzymanie nóg 15 cm nad podłogą',

  // Ski erg
  'ski-erg': 'SkiErg (ergometr narciarski)',

  // Skull crusher
  'skull-crusher': 'Skull crusher (wyciskanie francuskie)',

  // Sled
  'sled-push': 'Pchanie sań',
  'sled-row': 'Wiosłowanie na saniach',

  // Smith machine / Suwnica
  'smith-machine-bench-press': 'Wyciskanie na suwnicy na ławce',
  'smith-machine-bent-over-row': 'Wiosłowanie na suwnicy w opadzie',
  'smith-machine-bulgarian-split': 'Bułgarski przysiad na suwnicy',
  'smith-machine-calf-raise': 'Wspięcia na palce na suwnicy',
  'smith-machine-decline-bench-press': 'Wyciskanie na suwnicy na ławce ze spadkiem',
  'smith-machine-front-squat': 'Przysiad przedni na suwnicy',
  'smith-machine-good-morning': 'Skłon na suwnicy (dzień dobry)',
  'smith-machine-hip-thrust': 'Wypychanie bioder na suwnicy',
  'smith-machine-incline-bench-press': 'Wyciskanie na suwnicy na ławce skośnej',
  'smith-machine-rdl': 'Martwy ciąg rumuński na suwnicy',
  'smith-machine-reverse-grip-bent-over-row': 'Wiosłowanie podchwytem na suwnicy w opadzie',
  'smith-machine-reverse-lunge': 'Wykrok wsteczny na suwnicy',
  'smith-machine-shoulder-press': 'Wyciskanie na suwnicy nad głowę',
  'smith-machine-shrug': 'Szragi na suwnicy',
  'smith-machine-split-squat': 'Przysiad w rozkroku na suwnicy',
  'smith-machine-squat': 'Przysiad na suwnicy',
  'smith-machine-upright-row': 'Wiosłowanie pionowe na suwnicy',

  // Snatch
  'snatch': 'Rwanie (snatch)',

  // Spider curl
  'spider-curl': 'Spider curl',
  'spiderman-push-up': 'Pompki Spidermana',

  // Split
  'split-jerk': 'Split jerk',
  'split-squat': 'Przysiad w rozkroku',
  'spoto-press': 'Wyciskanie Spoto',

  // Squat
  'squat': 'Przysiad ze sztangą',
  'squat-hold': 'Przysiad (trzymanie)',
  'squat-pulse': 'Przysiad z pulsacją',

  // Stability ball
  'stability-ball-hip-bridge': 'Mostek biodrowy na piłce stabilizacyjnej',
  'stability-ball-knee-tuck': 'Przyciąganie kolan na piłce stabilizacyjnej',
  'stability-ball-push-up': 'Pompki na piłce stabilizacyjnej',
  'stability-ball-push-up-hands-on-ball': 'Pompki z rękami na piłce stabilizacyjnej',
  'stability-ball-wall-squat': 'Przysiad przy ścianie z piłką stabilizacyjną',

  // Stair
  'stair-climber': 'Stepper (schody)',

  // Standing
  'standing-adductor-stretch': 'Rozciąganie przywodzicieli stojąc',
  'standing-calf-raise': 'Wspięcia na palce stojąc',
  'standing-calf-stretch': 'Rozciąganie łydki stojąc',
  'standing-forward-fold': 'Skłon w przód stojąc',
  'standing-forward-fold-to-half-lift': 'Skłon w przód z półuniesieniem',
  'standing-hip-abduction': 'Odwodzenie biodra stojąc',
  'standing-quad-stretch': 'Rozciąganie czworogłowego stojąc',
  'standing-side-bend': 'Skłon boczny stojąc',
  'standing-side-bend-flow': 'Skłony boczne stojąc (flow)',
  'standing-split': 'Szpagat stojąc',

  // Stationary bike
  'stationary-bike': 'Rower stacjonarny',

  // Step
  'step-up-to-balance': 'Wejście na stopień z balansem',
  'step-ups': 'Wejścia na stopień',

  // Stiff leg
  'stiff-leg-deadlift': 'Martwy ciąg na prostych nogach',

  // Straight arm
  'straight-arm-pulldown': 'Ściąganie prostymi ramionami na wyciągu',
  'straight-bar-cable-front-raise': 'Unoszenie drążka prostego na wyciągu w przód',
  'straight-bar-dips': 'Dipy na prostym drążku',

  // Strict curl
  'strict-curl': 'Uginanie ramion ścisłe',

  // Suitcase carry
  'suitcase-carry': 'Noszenie walizki (suitcase carry)',

  // Sumo
  'sumo-deadlift': 'Martwy ciąg sumo',
  'sumo-squat': 'Przysiad sumo',

  // Superman
  'superman': 'Superman (unoszenie w leżeniu przodem)',

  // Supine
  'supine-spinal-twist': 'Skręt kręgosłupa leżąc na plecach',
  'supine-windshield-wipers': 'Wycieraczki leżąc na plecach',

  // Supported
  'supported-single-leg-stand': 'Stanie na jednej nodze z podparciem',

  // Svend press
  'svend-press': 'Svend press',

  // T-bar row
  't-bar-row': 'Wiosłowanie T-bar',

  // Tandem
  'tandem-stance': 'Postawa tandem',

  // Thoracic
  'thoracic-bridge': 'Mostek piersiowy',

  // Thread the needle
  'thread-the-needle': 'Przewlekanie nici',
  'thread-the-needle-flow': 'Przewlekanie nici (flow)',

  // Three legged dog
  'three-legged-dog': 'Trójnożny pies w dół',

  // Thruster
  'thruster': 'Thruster (przysiad z wyciskaniem)',

  // Toes to bar
  'toes-to-bar': 'Palce do drążka (toes to bar)',

  // Torso twists
  'torso-twists': 'Skręty tułowia',

  // Treadmill
  'treadmill-running': 'Bieganie na bieżni',

  // Tricep
  'tricep-kickback': 'Prostowanie ramion z hantlą w tył',
  'tricep-pushdown': 'Prostowanie ramion na wyciągu',
  'triceps-dip-hold-bars': 'Podpora na poręczach (trzymanie)',
  'triceps-dip-hold-bench': 'Dipy na ławce (trzymanie)',

  // TRX
  'trx-bicep-curl': 'Uginanie ramion na TRX',
  'trx-chest-press': 'Wyciskanie na TRX',
  'trx-face-pull': 'Face pull na TRX',
  'trx-hamstring-curl': 'Uginanie nóg na TRX',
  'trx-lunge': 'Wykrok na TRX',
  'trx-pistol-squat': 'Przysiad pistoletowy na TRX',
  'trx-plank': 'Plank na TRX',
  'trx-row': 'Wiosłowanie na TRX',
  'trx-side-plank': 'Plank boczny na TRX',
  'trx-squat': 'Przysiad na TRX',
  'trx-tricep-extension': 'Prostowanie ramion na TRX',
  'trx-y-fly': 'Y-fly na TRX',

  // Upright row
  'upright-row': 'Wiosłowanie pionowe ze sztangą',

  // V-bar
  'v-bar-lat-pulldown': 'Ściąganie V-drążkiem na wyciągu górnym',
  'v-bar-tricep-pushdown': 'Prostowanie ramion V-drążkiem na wyciągu',

  // V-sit / V-ups
  'v-sit': 'V-sit',
  'v-ups': 'V-ups (składanka)',

  // Walking
  'walking': 'Spacer',
  'walking-lunge': 'Wykroki w marszu',

  // Wall
  'wall-ball': 'Rzut piłką o ścianę (wall ball)',
  'wall-hamstring-stretch': 'Rozciąganie dwugłowego uda przy ścianie',
  'wall-push-ups': 'Pompki o ścianę',
  'wall-sit': 'Krzesełko przy ścianie',

  // Weighted
  'weighted-dips': 'Dipy z obciążeniem',
  'weighted-pull-up': 'Podciąganie z obciążeniem',
  'weighted-wall-crunch': 'Brzuszki przy ścianie z obciążeniem',

  // Wide grip
  'wide-grip-bench-press': 'Wyciskanie szerokim chwytem na ławce',
  'wide-grip-pull-ups': 'Podciąganie szerokim chwytem',
  'wide-grip-push-ups': 'Pompki szerokim chwytem',
  'wide-grip-seated-cable-row': 'Wiosłowanie szerokim chwytem na wyciągu siedząc',

  // Wide legged
  'wide-legged-forward-fold': 'Skłon w przód w szerokim rozkroku',
  'wide-stance-leg-press': 'Prasa do nóg w szerokim rozstawie',

  // World's greatest stretch
  'worlds-greatest-stretch': 'Najlepsze rozciąganie świata',

  // Wrist
  'wrist-curl': 'Uginanie nadgarstków z hantlami (oburęcz)',
  'wrist-roller': 'Roller nadgarstkowy',

  // Zercher
  'zercher-squat': 'Przysiad Zerchera',

  // Zottman
  'zottman-curl': 'Uginanie ramion Zottmana',
};

function escapeSql(str) {
  if (str == null) return null;
  return str.replace(/'/g, "''");
}

function toTextArray(arr) {
  if (!arr || arr.length === 0) return "'{}'";
  const escaped = arr.map(s => `"${escapeSql(s)}"`).join(',');
  return `'{${escaped}}'`;
}

function toImageUrl(images) {
  if (!images?.flat) return { imageUrl: null, imageUrlPeak: null };
  const flat = images.flat;
  const start = flat.start || flat.main || null;
  const peak = flat.peak || null;
  return {
    imageUrl: start ? IMAGE_BASE + start : null,
    imageUrlPeak: peak ? IMAGE_BASE + peak : null,
  };
}

function translateName(id, nameEn) {
  return TRANSLATIONS[id] || nameEn;
}

// ========== GOOGLE TRANSLATE HELPERS ==========
const CACHE_FILE = join(__dirname, '.translation-cache.json');

function loadCache() {
  if (existsSync(CACHE_FILE)) {
    return JSON.parse(readFileSync(CACHE_FILE, 'utf-8'));
  }
  return {};
}

function saveCache(cache) {
  writeFileSync(CACHE_FILE, JSON.stringify(cache, null, 2), 'utf-8');
}

async function translateText(text, cache) {
  if (!text) return null;
  if (cache[text]) return cache[text];

  try {
    const res = await translate(text, { from: 'en', to: 'pl' });
    const translated = res.text;
    cache[text] = translated;
    return translated;
  } catch (err) {
    console.warn(`  Translation failed for: "${text.substring(0, 50)}..." — ${err.message}`);
    return text; // fallback to English
  }
}

async function translateArray(arr, cache) {
  if (!arr || arr.length === 0) return [];
  const results = [];
  for (const item of arr) {
    results.push(await translateText(item, cache));
  }
  return results;
}

function sleep(ms) {
  return new Promise(resolve => setTimeout(resolve, ms));
}

async function main() {
  console.log('Fetching exercises.json from RepDB...');
  const response = await fetch(REPDB_URL);
  const data = await response.json();
  const exercises = data.exercises;
  console.log(`Got ${exercises.length} exercises`);

  // Load translation cache
  const cache = loadCache();
  const cacheHits = { desc: 0, instr: 0, tips: 0 };
  console.log(`Translation cache loaded: ${Object.keys(cache).length} entries`);

  // Stats
  let translated = 0;
  let untranslated = 0;
  const missing = [];

  let sql = `-- liquibase formatted sql

-- changeset gym-progress:005_repdb_exercises runOnChange:true

-- Add new columns for RepDB data
ALTER TABLE exercises ADD COLUMN IF NOT EXISTS repdb_id VARCHAR(100) UNIQUE;
ALTER TABLE exercises ADD COLUMN IF NOT EXISTS name_en VARCHAR(500);
ALTER TABLE exercises ADD COLUMN IF NOT EXISTS description TEXT;
ALTER TABLE exercises ADD COLUMN IF NOT EXISTS instructions TEXT[];
ALTER TABLE exercises ADD COLUMN IF NOT EXISTS tips TEXT[];
ALTER TABLE exercises ADD COLUMN IF NOT EXISTS secondary_muscles TEXT[];
ALTER TABLE exercises ADD COLUMN IF NOT EXISTS difficulty VARCHAR(20);
ALTER TABLE exercises ADD COLUMN IF NOT EXISTS body_part VARCHAR(50);
ALTER TABLE exercises ADD COLUMN IF NOT EXISTS image_url_peak VARCHAR(500);
ALTER TABLE exercises ADD COLUMN IF NOT EXISTS description_pl TEXT;
ALTER TABLE exercises ADD COLUMN IF NOT EXISTS instructions_pl TEXT[];
ALTER TABLE exercises ADD COLUMN IF NOT EXISTS tips_pl TEXT[];

-- Remove old seed exercises (from 004) — first clear FK references
DELETE FROM workout_exercises WHERE exercise_id IN (SELECT id FROM exercises WHERE is_default = true);
DELETE FROM exercises WHERE is_default = true;

-- Insert RepDB exercises
`;

  for (let i = 0; i < exercises.length; i++) {
    const ex = exercises[i];
    const category = CATEGORY_MAP[ex.category] || 'STRENGTH';
    const { imageUrl, imageUrlPeak } = toImageUrl(ex.images);
    const equipment = ex.equipment
      ? (Array.isArray(ex.equipment) ? ex.equipment : [ex.equipment])
      : [];
    const primaryMuscles = ex.primary_muscles || [];
    const secondaryMuscles = ex.secondary_muscles || [];
    const instructions = ex.instructions_en || [];
    const tips = ex.tips_en || [];

    const namePl = translateName(ex.id, ex.name_en);
    if (TRANSLATIONS[ex.id]) {
      translated++;
    } else {
      untranslated++;
      missing.push(ex.id + ' | ' + ex.name_en);
    }

    // Translate description, instructions, tips to Polish
    const descPl = await translateText(ex.description_en, cache);
    const instrPl = await translateArray(instructions, cache);
    const tipsPl = await translateArray(tips, cache);

    // Rate limit: small delay every 10 exercises to avoid Google throttling
    if ((i + 1) % 10 === 0) {
      saveCache(cache); // periodic save
      console.log(`  ${i + 1}/${exercises.length} translated...`);
      await sleep(200);
    }

    const name = escapeSql(namePl);
    const nameEn = escapeSql(ex.name_en);
    const description = ex.description_en ? `'${escapeSql(ex.description_en)}'` : 'NULL';
    const descriptionPl = descPl ? `'${escapeSql(descPl)}'` : 'NULL';
    const repdbId = escapeSql(ex.id);
    const difficulty = ex.difficulty ? `'${escapeSql(ex.difficulty)}'` : 'NULL';
    const bodyPart = ex.body_part ? `'${escapeSql(ex.body_part)}'` : 'NULL';
    const imgUrl = imageUrl ? `'${escapeSql(imageUrl)}'` : 'NULL';
    const imgUrlPeak = imageUrlPeak ? `'${escapeSql(imageUrlPeak)}'` : 'NULL';

    sql += `INSERT INTO exercises (id, name, name_en, category, muscle_groups, secondary_muscles, equipment, image_url, image_url_peak, is_default, repdb_id, description, instructions, tips, difficulty, body_part, description_pl, instructions_pl, tips_pl) VALUES (uuid_generate_v4(), '${name}', '${nameEn}', '${category}', ${toTextArray(primaryMuscles)}, ${toTextArray(secondaryMuscles)}, ${toTextArray(equipment)}, ${imgUrl}, ${imgUrlPeak}, true, '${repdbId}', ${description}, ${toTextArray(instructions)}, ${toTextArray(tips)}, ${difficulty}, ${bodyPart}, ${descriptionPl}, ${toTextArray(instrPl)}, ${toTextArray(tipsPl)});\n`;
  }

  sql += `\n-- rollback DELETE FROM exercises WHERE repdb_id IS NOT NULL;\n`;

  // Final cache save
  saveCache(cache);

  writeFileSync(OUTPUT, sql, 'utf-8');
  console.log(`\nWritten ${OUTPUT} (${exercises.length} exercises)`);
  console.log(`Names — Translated: ${translated}, Untranslated (English fallback): ${untranslated}`);
  console.log(`Translation cache: ${Object.keys(cache).length} entries saved`);
  if (missing.length > 0) {
    console.log('\nMissing name translations:');
    missing.forEach(m => console.log('  ' + m));
  }
}

main().catch(err => {
  console.error(err);
  process.exit(1);
});
