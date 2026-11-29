-- liquibase formatted sql

-- changeset gym-progress:004_seed_default_exercises

-- Klatka piersiowa
INSERT INTO exercises (id, name, category, muscle_groups, equipment, image_url, is_default) VALUES
(uuid_generate_v4(), 'Wyciskanie sztangi na ławce płaskiej', 'STRENGTH', ARRAY['Klatka piersiowa','Triceps','Barki'], ARRAY['Sztanga'], 'https://exercise-dataset.com/images/flat/barbell-bench-press-start.webp', true),
(uuid_generate_v4(), 'Wyciskanie hantli na ławce płaskiej', 'STRENGTH', ARRAY['Klatka piersiowa','Triceps','Barki'], ARRAY['Hantle'], 'https://exercise-dataset.com/images/flat/dumbbell-bench-press-start.webp', true),
(uuid_generate_v4(), 'Wyciskanie na ławce skośnej', 'STRENGTH', ARRAY['Klatka piersiowa','Triceps','Barki'], ARRAY['Sztanga'], 'https://exercise-dataset.com/images/flat/incline-barbell-bench-press-start.webp', true),
(uuid_generate_v4(), 'Rozpiętki z hantlami', 'STRENGTH', ARRAY['Klatka piersiowa'], ARRAY['Hantle'], 'https://exercise-dataset.com/images/flat/flat-db-fly-start.webp', true),
(uuid_generate_v4(), 'Pompki', 'STRENGTH', ARRAY['Klatka piersiowa','Triceps','Barki'], ARRAY['Ciężar własny ciała'], 'https://exercise-dataset.com/images/flat/push-up-start.webp', true),
(uuid_generate_v4(), 'Dipy na poręczach', 'STRENGTH', ARRAY['Klatka piersiowa','Triceps','Barki'], ARRAY['Ciężar własny ciała'], 'https://exercise-dataset.com/images/flat/chest-dips-start.webp', true),

-- Plecy
(uuid_generate_v4(), 'Podciąganie na drążku', 'STRENGTH', ARRAY['Plecy','Biceps'], ARRAY['Ciężar własny ciała'], 'https://exercise-dataset.com/images/flat/pull-up-start.webp', true),
(uuid_generate_v4(), 'Wiosłowanie sztangą', 'STRENGTH', ARRAY['Plecy','Biceps','Barki'], ARRAY['Sztanga'], 'https://exercise-dataset.com/images/flat/barbell-row-start.webp', true),
(uuid_generate_v4(), 'Wiosłowanie hantlami', 'STRENGTH', ARRAY['Plecy','Biceps','Barki'], ARRAY['Hantle'], 'https://exercise-dataset.com/images/flat/bent-over-db-row-start.webp', true),
(uuid_generate_v4(), 'Martwy ciąg', 'STRENGTH', ARRAY['Plecy','Nogi','Dolne plecy'], ARRAY['Sztanga'], 'https://exercise-dataset.com/images/flat/deadlift-start.webp', true),
(uuid_generate_v4(), 'Przyciąganie wyciągu górnego', 'STRENGTH', ARRAY['Plecy','Biceps'], ARRAY['Wyciąg'], 'https://exercise-dataset.com/images/flat/lat-pulldown-start.webp', true),
(uuid_generate_v4(), 'Przyciąganie wyciągu dolnego', 'STRENGTH', ARRAY['Plecy','Biceps'], ARRAY['Wyciąg'], 'https://exercise-dataset.com/images/flat/seated-cable-row-start.webp', true),

-- Nogi
(uuid_generate_v4(), 'Przysiad ze sztangą', 'STRENGTH', ARRAY['Nogi','Pośladki'], ARRAY['Sztanga'], 'https://exercise-dataset.com/images/flat/squat-start.webp', true),
(uuid_generate_v4(), 'Wykroki z hantlami', 'STRENGTH', ARRAY['Nogi','Pośladki'], ARRAY['Hantle'], 'https://exercise-dataset.com/images/flat/db-lunge-start.webp', true),
(uuid_generate_v4(), 'Leg press', 'STRENGTH', ARRAY['Nogi','Pośladki'], ARRAY['Maszyna'], 'https://exercise-dataset.com/images/flat/leg-press-start.webp', true),
(uuid_generate_v4(), 'Wypychanie nóg', 'STRENGTH', ARRAY['Nogi'], ARRAY['Maszyna'], 'https://exercise-dataset.com/images/flat/leg-extension-start.webp', true),
(uuid_generate_v4(), 'Uginanie nóg', 'STRENGTH', ARRAY['Nogi'], ARRAY['Maszyna'], 'https://exercise-dataset.com/images/flat/leg-curl-start.webp', true),
(uuid_generate_v4(), 'Wspięcia na palce', 'STRENGTH', ARRAY['Łydki'], ARRAY['Sztanga'], 'https://exercise-dataset.com/images/flat/barbell-calf-raise-start.webp', true),
(uuid_generate_v4(), 'Bulgarian split squat', 'STRENGTH', ARRAY['Nogi','Pośladki'], ARRAY['Hantle'], 'https://exercise-dataset.com/images/flat/bulgarian-split-squat-start.webp', true),

-- Barki
(uuid_generate_v4(), 'Wyciskanie sztangi nad głowę', 'STRENGTH', ARRAY['Barki','Triceps'], ARRAY['Sztanga'], 'https://exercise-dataset.com/images/flat/ohp-start.webp', true),
(uuid_generate_v4(), 'Wyciskanie hantli nad głowę', 'STRENGTH', ARRAY['Barki','Triceps'], ARRAY['Hantle'], 'https://exercise-dataset.com/images/flat/dumbbell-shoulder-press-start.webp', true),
(uuid_generate_v4(), 'Unoszenie hantli bokiem', 'STRENGTH', ARRAY['Barki'], ARRAY['Hantle'], 'https://exercise-dataset.com/images/flat/lateral-raise-start.webp', true),
(uuid_generate_v4(), 'Unoszenie hantli w przód', 'STRENGTH', ARRAY['Barki'], ARRAY['Hantle'], 'https://exercise-dataset.com/images/flat/dumbbell-front-raise-start.webp', true),
(uuid_generate_v4(), 'Wznosy hantli w opadzie', 'STRENGTH', ARRAY['Barki'], ARRAY['Hantle'], 'https://exercise-dataset.com/images/flat/dumbbell-reverse-fly-start.webp', true),
(uuid_generate_v4(), 'Arnold Press', 'STRENGTH', ARRAY['Barki','Triceps'], ARRAY['Hantle'], 'https://exercise-dataset.com/images/flat/arnold-press-start.webp', true),

-- Biceps
(uuid_generate_v4(), 'Uginanie ramion ze sztangą', 'STRENGTH', ARRAY['Biceps'], ARRAY['Sztanga'], 'https://exercise-dataset.com/images/flat/barbell-curl-start.webp', true),
(uuid_generate_v4(), 'Uginanie ramion z hantlami', 'STRENGTH', ARRAY['Biceps'], ARRAY['Hantle'], 'https://exercise-dataset.com/images/flat/bicep-curl-start.webp', true),
(uuid_generate_v4(), 'Uginanie ramion młotkiem', 'STRENGTH', ARRAY['Biceps','Przedramiona'], ARRAY['Hantle'], 'https://exercise-dataset.com/images/flat/hammer-curl-start.webp', true),
(uuid_generate_v4(), 'Uginanie na modlitewniku', 'STRENGTH', ARRAY['Biceps'], ARRAY['Sztanga'], 'https://exercise-dataset.com/images/flat/barbell-preacher-curl-start.webp', true),

-- Triceps
(uuid_generate_v4(), 'Wyciskanie francuskie', 'STRENGTH', ARRAY['Triceps'], ARRAY['Sztanga'], 'https://exercise-dataset.com/images/flat/lying-tricep-extension-start.webp', true),
(uuid_generate_v4(), 'Prostowanie ramion na wyciągu', 'STRENGTH', ARRAY['Triceps'], ARRAY['Wyciąg'], 'https://exercise-dataset.com/images/flat/cable-tricep-extension-start.webp', true),
(uuid_generate_v4(), 'Pompki tyłem na ławce', 'STRENGTH', ARRAY['Triceps','Barki'], ARRAY['Ciężar własny ciała'], 'https://exercise-dataset.com/images/flat/bench-dips-start.webp', true),
(uuid_generate_v4(), 'Wyciskanie hantli nad głowę (triceps)', 'STRENGTH', ARRAY['Triceps'], ARRAY['Hantle'], 'https://exercise-dataset.com/images/flat/single-arm-dumbbell-overhead-tricep-extension-start.webp', true),

-- Brzuch
(uuid_generate_v4(), 'Brzuszki', 'STRENGTH', ARRAY['Brzuch'], ARRAY['Ciężar własny ciała'], 'https://exercise-dataset.com/images/flat/sit-ups-start.webp', true),
(uuid_generate_v4(), 'Plank', 'STRENGTH', ARRAY['Brzuch'], ARRAY['Ciężar własny ciała'], 'https://exercise-dataset.com/images/flat/plank-main.webp', true),
(uuid_generate_v4(), 'Unoszenie nóg w zwisie', 'STRENGTH', ARRAY['Brzuch'], ARRAY['Ciężar własny ciała'], 'https://exercise-dataset.com/images/flat/hanging-leg-raise-start.webp', true),
(uuid_generate_v4(), 'Russian twist', 'STRENGTH', ARRAY['Brzuch'], ARRAY['Ciężar własny ciała'], 'https://exercise-dataset.com/images/flat/russian-twist-start.webp', true),
(uuid_generate_v4(), 'Mountain climbers', 'STRENGTH', ARRAY['Brzuch','Nogi'], ARRAY['Ciężar własny ciała'], 'https://exercise-dataset.com/images/flat/mountain-climbers-start.webp', true),
(uuid_generate_v4(), 'Ab wheel rollout', 'STRENGTH', ARRAY['Brzuch','Plecy'], ARRAY['Ab wheel'], 'https://exercise-dataset.com/images/flat/ab-wheel-rollout-start.webp', true),

-- Cardio
(uuid_generate_v4(), 'Bieganie', 'CARDIO', ARRAY['Nogi'], ARRAY['Bieżnia'], 'https://exercise-dataset.com/images/flat/running-main.webp', true),
(uuid_generate_v4(), 'Rower stacjonarny', 'CARDIO', ARRAY['Nogi'], ARRAY['Rower'], 'https://exercise-dataset.com/images/flat/air-bike-main.webp', true),
(uuid_generate_v4(), 'Burpees', 'CARDIO', ARRAY['Nogi','Klatka piersiowa','Brzuch'], ARRAY['Ciężar własny ciała'], 'https://exercise-dataset.com/images/flat/burpees-main.webp', true),
(uuid_generate_v4(), 'Bicie linami', 'CARDIO', ARRAY['Nogi','Plecy','Barki','Brzuch'], ARRAY['Liny treningowe'], 'https://exercise-dataset.com/images/flat/battle-ropes-main.webp', true),
(uuid_generate_v4(), 'Skakanka', 'CARDIO', ARRAY['Nogi','Łydki'], ARRAY['Skakanka'], 'https://exercise-dataset.com/images/flat/jump-rope-main.webp', true),
(uuid_generate_v4(), 'Box jumps', 'CARDIO', ARRAY['Nogi','Pośladki'], ARRAY['Skrzynka'], 'https://exercise-dataset.com/images/flat/box-jump-start.webp', true),

-- Stretching
(uuid_generate_v4(), 'Rozciąganie', 'FLEXIBILITY', ARRAY[]::TEXT[], ARRAY[]::TEXT[], 'https://images.unsplash.com/photo-1544367567-0f2fcb009e0b?w=400&h=300&fit=crop', true);

-- rollback DELETE FROM exercises WHERE is_default = true;
