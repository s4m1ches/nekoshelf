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

## 7. Мини-маскот, ещё 3 позы (лист из шага 1 и мини из шага 5 во вложении)

Каждую позу отдельным запросом. Кадр, масштаб и толщина линии — как у мини из шага 5:
вложи и лист персонажа, и уже готовую мини-картинку.

```
Same character as in the attached reference sheet, drawn exactly like the attached
small chibi (same size, same big head, same line weight). Side view, {POSE}.
The bottom of the drawing is a perfectly flat horizontal line, as if she is on top
of a bookcase. Wide canvas (9:5). Black ink manga line art, flat cel shading in 2
light gray tones, no halftone dots, no gradients, no color. Transparent background,
no text.
```

Вместо `{POSE}`:
- `mini_2`: `sitting on the edge with her legs dangling down in front, holding an open book on her knees, tail curled beside her`
- `mini_3`: `curled up asleep like a cat, head on her folded arms, a closed book next to her, tail wrapped around her`
- `mini_4`: `lying on her back, stretching her arms up and holding a book above her face, one leg crossed over the other, tail swinging down over the edge`

## 8. Деревянные таблички вкладок (3:1, две картинки)

Вкладки «Книги / Манга / Всё». Текст подставит лаунчер, на картинке его быть не должно.
Рамку шкафа из шага 6 вложи как образец дерева.

```
A single small wooden sign plank in the same style as the attached bookcase: a
horizontal board with rounded top corners and a flat bottom edge, as if it stands
on top of the bookcase. Subtle wood grain, black ink manga line art.
{TONE}
Wide canvas (3:1), the plank fills the whole canvas. No text, no letters, no
decorations, no halftone dots, no gradients, no color. Transparent background.
```

Вместо `{TONE}`:
- `tab_active`: `Dark board: almost black flat fill with lighter grain lines, so white text on it is easy to read.`
- `tab_idle`: `Light board: very light gray flat fill, so black text on it is easy to read.`

## 9. Рамки тушью (квадрат 1:1, четыре картинки)

Эти рамки лаунчер разрежет на углы и края и растянет на карточки любого размера.
Поэтому линия должна быть **одинаковой толщины по всему периметру**, без клякс и
штрихов посередине сторон — всё «рисованное» живёт в углах.

```
A {SHAPE} drawn with a single black ink brush line, like a panel border in a manga.
The line has a slightly hand-drawn feel but the SAME thickness all the way around,
about 1/40 of the image width. {EXTRA}
Square canvas (1:1), the shape fills the canvas with a small margin. Inside the
shape: pure white. Outside the shape: transparent. No text, no hatching, no
halftone dots, no gradients, no color, nothing in the middle of the sides.
```

Вместо `{SHAPE}` / `{EXTRA}`:
- `frame_card`: `rounded rectangle (corner radius about 1/8 of the width)` / `Nothing else.`
- `frame_button`: `rounded rectangle (corner radius about 1/6 of the width), line a bit thicker` / `A solid black drop shadow of the same rounded shape, offset slightly down and to the right, like a pressed manga button.`
- `bubble`: `speech bubble shaped as a rounded rectangle (corner radius about 1/5 of the width), without a tail` / `Nothing else.`
- `bubble_tail`: `small speech bubble tail: a short triangle pointing down, with only its two slanted sides drawn` / `The top side is open (no line on top), the inside is white, wide canvas instead of square (3:2).`

Проверить: углы скруглены одинаково, белая середина без пятен, снаружи прозрачно.

## 10. Куда класть

Всё в `Maskot/src` с такими именами:
`mini_2.png`, `mini_3.png`, `mini_4.png`, `tab_active.png`, `tab_idle.png`,
`frame_card.png`, `frame_button.png`, `bubble.png`, `bubble_tail.png`.

---

Если в углу картинки стоит водяной знак Gemini, ничего страшного: обрежу при
подготовке.
