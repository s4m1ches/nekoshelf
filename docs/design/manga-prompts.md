# Промпты для Gemini: стиль «Манга»

Порядок важен: сначала лист персонажа (шаг 1), потом каждую следующую картинку
генерируем **с этим листом во вложении**, чтобы героиня везде была одинаковой.
Один промпт — одна картинка. Промпты на английском: Gemini держит стиль точнее.

Общий стиль (уже вписан в каждый промпт):
чёрная линия + 2–3 плоских серых тона, без растровых точек и градиентов,
прозрачный фон, без текста. Точки при уменьшении до размера E6 дают муар,
поэтому скринтон рисует сам лаунчер.

Готовые PNG складывай куда удобно и пришли путь — дальше обрежу, уменьшу
и проверю на читалке.

---

## 1. Лист персонажа (утверждаем первым)

```
Character reference sheet of an original anime catgirl mascot for an e-reader app.
Cheerful young woman with fluffy cat ears and a long fluffy cat tail, light hair in
two low twin tails tied with dark ribbon bows, one small hair clip, big expressive
eyes, oversized cozy knit sweater with long sleeves covering her hands, short
pleated dark skirt, knee socks.
Show: full body front view, full body 3/4 view, back view (tail visible), and a row
of 6 head close-ups with expressions: happy wink, excited, sleepy, worried, proud,
sad.
Style: black ink manga line art, bold clean outer contour and thinner inner lines,
flat cel shading in 2-3 light gray tones only, no halftone dots, no screentone, no
gradients, no color. Pure white or transparent background, no text, no labels.
Clear silhouette that stays readable when shrunk to a small icon.
```

Проверить: силуэт читается мелко (ушки, хвост, хвостики), лицо не слишком детальное.

## 2. Маскот, 6 поз (каждую отдельно, лист из шага 1 во вложении)

Начало промпта одно и то же, меняется только строка `Pose:`:

```
Same character as in the attached reference sheet, exactly the same design, hair,
clothes and proportions. Full body, single character, centered, square canvas.
Pose: <POSE>
Style: black ink manga line art, bold clean outer contour, thinner inner lines,
flat cel shading in 2-3 light gray tones, no halftone dots, no screentone, no
gradients, no color. Transparent background, no ground shadow, no text.
Readable at 220x200 px.
```

Подставить в `<POSE>`:

1. **Обычный день:** `lying on her stomach, propped on elbows, reading an open book, winking at the viewer, tail curled up behind her.`
2. **Серия:** `standing, both fists raised in excitement, eyes closed in a big happy smile, tail straight up, small sparkle lines around her.`
3. **Поздняя ночь:** `sleepy, wearing loose pajamas instead of the sweater, hugging a big pillow, half-closed eyes, ears drooping, holding a closed book.`
4. **Мало заряда:** `sitting, holding up a large empty battery icon with both hands, worried face, ears flat, small sweat drop.`
5. **Дочитали книгу:** `standing, hugging a closed book to her chest, proud glowing smile, eyes closed, tail swishing, small sparkles.`
6. **Давно не читали:** `sitting on the floor hugging her knees, sad lonely face, ears down, tail wrapped around her feet, a closed book beside her.`

## 3. Ушки над ярлыком «Сейчас читаю» (широкая, 7:1)

```
A pair of cat ears peeking up from behind a horizontal edge, drawn alone without
the character: two upright fluffy cat ears, spaced wide apart, left and right,
symmetric, black ink outline with a light gray inner ear and small fur tufts.
The bottom edge of both ears is cut perfectly straight and horizontal, as if they
stand behind a sign. Very wide horizontal canvas (7:1), lots of empty space
between the ears. Black ink manga line art, flat gray, no halftone dots, no
gradients. Transparent background, no text.
```

## 4. Ушки над вкладкой (6:1)

Тот же промпт, что в шаге 3, но `Very wide horizontal canvas (6:1)` и
`two small upright cat ears, close to each other`.

## 5. Мини-маскот на шкафу (лист из шага 1 во вложении)

```
Same character as in the attached reference sheet, drawn as a small chibi version
with a big head. Side view, lying on her stomach on a flat surface and reading a
book, legs bent up behind her, tail hanging down over the edge. The bottom of the
drawing is a perfectly flat horizontal line, as if she lies on top of a bookcase.
Wide canvas (9:5). Black ink manga line art, flat cel shading in 2 light gray
tones, no halftone dots, no gradients, no color. Transparent background, no text.
```

## 6. Рамка шкафа (2:1)

```
Front view of an empty wooden bookcase frame, illustration for an e-reader app.
Wide canvas (2:1). Only the frame: a top crown board, two side posts and two
horizontal shelf planks, the first plank at 47% of the height and the second at
the very bottom. The back of the bookcase is fully transparent, with no back panel
and nothing inside the shelves, so a picture can show through. The left part of the
top board is flat and empty, a cat will be placed there later. Subtle wood grain,
a thin climbing vine with a few leaves on the right post.
Black ink manga line art, flat light gray fill on the wood, no halftone dots, no
gradients, no color. Transparent background, no books, no text.
```

Проверить: внутри правда прозрачно, полки ровно горизонтальные.

---

Если в углу картинки стоит водяной знак Gemini, ничего страшного: обрежу при
подготовке.
