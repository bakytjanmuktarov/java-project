# Plagiarism & Text Similarity Checker (Java)

[Русская версия ниже](#русская-версия)

This program compares two text files. It shows how similar they are, finds the copied phrases, and writes a report with a risk level (LOW, MODERATE or HIGH).

## Links (Ссылки)

- Presentation (Презентация): <ВСТАВЬТЕ ССЫЛКУ / PASTE LINK>
- Video (Видео): <ВСТАВЬТЕ ССЫЛКУ / PASTE LINK>

## How to run

You need JDK 11 or newer.

```bash
javac src/PlagiarismChecker.java

java -cp src PlagiarismChecker                                          # doc_a.txt + doc_b.txt -> report_output.txt
java -cp src PlagiarismChecker doc_a.txt doc_b.txt report_output.txt    # your own files
java -cp src PlagiarismChecker doc_a.txt doc_b.txt report_output.txt stopwords   # ignore stop words
java -cp src PlagiarismChecker --test                                   # run all tests
```

The report is printed on the screen and saved in the output file.

In IntelliJ: put your texts in `doc_a.txt` and `doc_b.txt` and press Run. To use other file names or `--test`, open **Run -> Edit Configurations** and write them in **Program arguments**.

## Files

```
src/PlagiarismChecker.java         all the code (21 functions)
doc_a.txt, doc_b.txt               example input files
report_output.txt                  example report
tests/testNN/doc_a.txt             input file A
tests/testNN/doc_b.txt             input file B
tests/testNN/expected_output.txt   the correct report
tests/testNN/report_output.txt     report made by the program (created when you run the tests)
tests/test11/use_stopwords.txt     a flag: stop words are ON in this test
```

## Overview

### Design

The program has 6 parts. Each part has its own functions.

1. **Files.** `readFile` reads a file with `Scanner`. `writeFile` writes the report with `PrintWriter`.
2. **Cleaning.** `cleanText` makes the text lower case and changes the signs `. , ! ? ; : " ' ( )` and tabs into spaces. `getWords` splits the text into words. It skips extra spaces and new lines. It can also remove stop words (`isStopWord`). The stop word list is in `main`, so it is easy to change.
3. **N-grams.** `makeNGrams` takes every 3 words in a row and makes a list of different phrases.
4. **Similarity.** `getUniqueWords`, `getCommon` and `jaccard` find the Jaccard similarity of unique words and of 3-grams. `findTopKeywords` finds the most used shared words.
5. **Report.** `getVerdict` finds the risk level. `buildPhraseSection` and `buildKeywordSection` make the lists. `analyze` builds the whole report. `percent` writes numbers like `55.56%`.
6. **Running.** `main` reads the arguments. `runTest` and `runAllTests` run the tests.

The function `analyze` works only with strings, not with files. So the normal run and the tests use the same code.

### Algorithms and data structures

- **Jaccard similarity:** J(A, B) = |A ∩ B| / |A ∪ B|. This means: shared items divided by all different items. The program does it two times: for unique words and for 3-grams.
- **N-grams (sliding window):** the words `a b c d` give the phrases `a b c` and `b c d`. This finds copied pieces of sentences, not only single words.
- **Data structures:** `ArrayList<String>` for words, phrases and shared items. A `boolean[]` array remembers which keywords are already chosen.
- **Verdict** uses the 3-gram similarity:

| 3-gram similarity | Verdict |
|---|---|
| less than 20% | LOW SIMILARITY |
| 20% to 50% | MODERATE SIMILARITY |
| more than 50% | HIGH SIMILARITY |

Why 3-grams and not only words? Test 05 has the same words in the opposite order. The words match 100%, but the 3-grams match 0%, so the verdict is LOW. If we used only words, the verdict would be HIGH for texts that are not copied.

### Edge cases

- **Empty document** (tests 07, 08): the bottom part of the Jaccard fraction is 0, so `jaccard` returns 0 and does not divide by zero. The report has a short note.
- **Less than 3 words** (tests 09, 10): 3-grams cannot be made, so the verdict uses the word similarity. The report has a short note.
- **Identical files** (test 02): 100% and HIGH SIMILARITY, with no errors.
- **Extra spaces, tabs and empty lines** (test 12): after cleaning, they do not change the result.

### Challenges

- **What is a word?** I had to decide how to treat signs like `.` and `,`. They are changed to spaces, so "efficiently. Hash maps" gives the 3-gram `data efficiently hash`. This 3-gram goes over the end of a sentence. The example in the task works the same way.
- **Checking the results.** I wrote a second small program in Python from the task text. It made the same reports for all the tests, so the expected files are correct.

### Possible improvements

- Cosine similarity or Levenshtein distance to find sentences where only a few words are changed.
- A containment score. If a short text is pasted inside a long text (test 04), Jaccard gives a lower number than we want.
- Stemming: "run" and "running" are different words now.
- Read the stop word list from a file.
- Show the copied parts inside the documents.

## Tests

There are 13 tests. Each test has its own input files and its own file with the correct report.

| No. | Case | Type | Result |
|---|---|---|---|
| 01 | Example from the task | normal | MODERATE |
| 02 | Identical documents | edge | HIGH |
| 03 | Completely different texts | normal | LOW |
| 04 | A paragraph is copied inside a longer text | normal | MODERATE (exactly 50%) |
| 05 | Same words in opposite order | normal | LOW |
| 06 | Only upper/lower case and signs are different | normal | HIGH |
| 07 | Document A is empty | edge | LOW + note |
| 08 | Both documents are empty | edge | LOW + note |
| 09 | One word in each document | edge | HIGH + note |
| 10 | A 2-word document against a long one | edge | LOW + note |
| 11 | Stop words are ON | normal | HIGH |
| 12 | Extra spaces, tabs and empty lines | edge | HIGH |
| 13 | Exactly 50% border | edge | MODERATE |

How to run: `java -cp src PlagiarismChecker --test`. Result: `13 / 13 tests passed`.

## Screenshots (Скриншоты)

**Program run and report**

<!-- Replace the line below with: ![Run](screenshots/run.png) -->
<ВСТАВЬТЕ СКРИНШОТ / PASTE SCREENSHOT: program run and report>

**Test result (13 / 13)**

<!-- Replace the line below with: ![Tests](screenshots/tests.png) -->
<ВСТАВЬТЕ СКРИНШОТ / PASTE SCREENSHOT: test result 13 / 13>

---

# Русская версия

Программа сравнивает два текстовых файла, считает, насколько они похожи, находит скопированные фразы и записывает отчёт в файл с оценкой риска плагиата (LOW, MODERATE или HIGH).

## Запуск

```bash
javac src/PlagiarismChecker.java

java -cp src PlagiarismChecker                                          # doc_a.txt + doc_b.txt -> report_output.txt
java -cp src PlagiarismChecker doc_a.txt doc_b.txt report_output.txt    # свои файлы
java -cp src PlagiarismChecker doc_a.txt doc_b.txt report_output.txt stopwords   # без стоп-слов
java -cp src PlagiarismChecker --test                                   # все тесты
```

Отчёт печатается на экран и записывается в выходной файл.

## Файлы

```
src/PlagiarismChecker.java    весь код (21 функция)
doc_a.txt, doc_b.txt          пример входных файлов
report_output.txt             пример отчёта
tests/testNN/doc_a.txt        входной файл A
tests/testNN/doc_b.txt        входной файл B
tests/testNN/expected_output.txt   правильный отчёт
tests/testNN/report_output.txt     отчёт программы (создаётся при запуске тестов)
tests/test11/use_stopwords.txt     флаг: в этом тесте стоп-слова включены
```

## Обзор

### Проектирование

Программа делает 5 шагов, и у каждого свои функции:

1. **Файлы.** `readFile` читает файл через `Scanner`, `writeFile` записывает отчёт через `PrintWriter`.
2. **Очистка.** `cleanText` переводит текст в нижний регистр и заменяет знаки `. , ! ? ; : " ' ( )` и табуляцию пробелами. `getWords` делит текст на слова (лишние пробелы и переводы строк пропускаются) и при желании убирает стоп-слова (`isStopWord`). Список стоп-слов задаётся в `main`.
3. **N-граммы.** `makeNGrams` берёт каждые 3 слова подряд и составляет список разных фраз.
4. **Сходство.** `getUniqueWords`, `getCommon` и `jaccard` считают Jaccard по уникальным словам и по 3-граммам. `findTopKeywords` ищет самые частые общие слова.
5. **Отчёт.** `getVerdict` определяет риск, `buildPhraseSection` и `buildKeywordSection` собирают списки, `analyze` собирает весь отчёт, `percent` форматирует проценты (например, `55.56%`).

Функция `analyze` работает только со строками и не знает про файлы, поэтому ею пользуются и обычный запуск, и тесты.

### Алгоритмы и структуры данных

- **Jaccard**: J(A, B) = |A ∩ B| / |A ∪ B|. Считается два раза: для множеств уникальных слов и для множеств 3-грамм.
- **N-граммы** («скользящее окно»): из слов `a b c d` получаются фразы `a b c` и `b c d`. Они находят скопированные фрагменты предложений, а не отдельные слова.
- **Структуры данных**: `ArrayList<String>` для слов, фраз и общих элементов, массив `boolean[]` для выбора самых частых слов.
- **Вердикт** определяется по сходству 3-грамм: меньше 20% — `LOW SIMILARITY`, от 20% до 50% включительно — `MODERATE SIMILARITY`, больше 50% — `HIGH SIMILARITY`.

Почему именно 3-граммы, а не слова: тест 05 содержит те же слова в обратном порядке. Слова совпадают на 100%, но 3-граммы на 0%, поэтому вердикт `LOW`. Одни только слова дали бы `HIGH` для текстов, которые не списаны.

### Граничные случаи

- **Пустой документ** (тесты 07, 08): знаменатель Jaccard равен 0, поэтому `jaccard` возвращает 0 вместо деления на ноль. В отчёте появляется пояснение.
- **Меньше 3 слов** (тесты 09, 10): 3-грамм составить нельзя, поэтому вердикт определяется по сходству слов, и в отчёте есть пояснение.
- **Одинаковые файлы** (тест 02): 100% и `HIGH SIMILARITY`, без ошибок.
- **Лишние пробелы, табуляция, пустые строки** (тест 12): после очистки это не влияет на результат.

### Сложности

- **Подсчёт слов и 3-грамм.** Сначала нужно было решить, что такое слово. Знаки препинания заменяются пробелами, поэтому фраза «efficiently. Hash maps» даёт 3-грамму `data efficiently hash`, которая пересекает границу предложения (как и в примере из задания).
- **Проверка правильности.** Ожидаемые отчёты всех тестов я пересчитал отдельной программой на Python, написанной по ТЗ, и отчёты совпали полностью.

### Возможные улучшения

- Косинусное сходство по частотам слов или расстояние Левенштейна, чтобы находить предложения, где изменено несколько слов.
- Метрика вложенности: если короткий текст целиком вставлен в длинный (тест 04), Jaccard получается ниже, чем хотелось бы.
- Стемминг: «run» и «running» сейчас разные слова.
- Чтение списка стоп-слов из файла.
- Подсветка совпавших фрагментов в тексте документов.

## Тесты

13 тестов, у каждого свой набор входных файлов и файл с правильным отчётом.

| № | Случай | Тип | Результат |
|---|---|---|---|
| 01 | Пример из задания | обычный | MODERATE |
| 02 | Одинаковые документы | граничный | HIGH |
| 03 | Совсем разные тексты | обычный | LOW |
| 04 | Абзац скопирован внутрь длинного текста | обычный | MODERATE (ровно 50%) |
| 05 | Те же слова в обратном порядке | обычный | LOW |
| 06 | Отличаются только регистром и знаками | обычный | HIGH |
| 07 | Документ A пустой | граничный | LOW + пояснение |
| 08 | Оба документа пустые | граничный | LOW + пояснение |
| 09 | По одному слову | граничный | HIGH + пояснение |
| 10 | Документ из 2 слов против длинного | граничный | LOW + пояснение |
| 11 | Стоп-слова включены | обычный | HIGH |
| 12 | Лишние пробелы, табы и пустые строки | граничный | HIGH |
| 13 | Граница 50% | граничный | MODERATE |

Запуск: `java -cp src PlagiarismChecker --test`. Результат: `13 / 13 tests passed`.

## Скриншоты

Скриншоты находятся в разделе **Screenshots** выше.
