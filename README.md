# link-preview

A lightweight Kotlin library that reads a link's metadata (title, description, image, author,
site name, date, logo and language) from the page's `<head>`, which it downloads and nothing more.
Sites like X, YouTube, Reddit, Instagram, TikTok, Facebook and Spotify get rules of their own.

```kotlin
implementation("io.github.mohannedabuhassira:link-preview:0.1.0")
```

## Usage

```kotlin
val linkPreview = LinkPreview()
val metadata = linkPreview.scrape("https://blog.github.com/open-source/git/highlights-from-git-2-98/")
println(metadata)

// Metadata(
//   url = "https://blog.github.com/open-source/git/highlights-from-git-2-98/",
//   title = "Highlights from Git 2.98",
//   description = "Git 2.98 speeds up pushes into large repositories and improves performance for …",
//   imageUrl = "https://blog.github.com/media/blog/highlights-from-git-2-98/header.png",
//   siteName = "The GitHub Blog",
//   author = "Elijah Newren",
//   date = "2026-12-21T17:30:16.000Z",
//   logoUrl = "https://blog.github.com/apple-touch-icon.png",
//   language = "en"
// )
```

`scrape` is safe to call from the main thread and never throws for a failed request. Fields the
page doesn't have are null.

| Field | What it is |
| --- | --- |
| `url` | The page's URL |
| `title` | The page's title |
| `description` | A short summary of the page |
| `imageUrl` | The page's image |
| `siteName` | The site's name |
| `author` | Who wrote it |
| `date` | When it was updated or published, in ISO 8601 |
| `logoUrl` | The site's logo |
| `language` | The page's language code, e.g. "en" |

## Options

```kotlin
val linkPreview = LinkPreview(
    httpClient = okHttpClient,
    userAgents = UserAgents.DEFAULT + "MyBot/1.0",
    cacheSize = 100,
    logger = LinkPreviewLogger.PRINT
)
```

- **`httpClient`**: your app's `OkHttpClient`, to share its connections and interceptors.
- **`userAgents`**: the user agents pages are fetched as, in order; the most complete answer wins.
  Add yours after `UserAgents.DEFAULT`.
- **`cacheSize`**: how many links are kept in memory, for a day. `0` turns it off.
- **`logger`**: where logs go. `LinkPreviewLogger.NONE` by default, or `LinkPreviewLogger.PRINT`.

## Benchmark

Against [unfurl](https://github.com/saket/unfurl) and
[metascraper](https://github.com/microlinkhq/metascraper) on 500 real-world links, link-preview
downloads about as much as unfurl and roughly four times less than metascraper, while giving
metadata similar to metascraper's and better than unfurl's. See [benchmark](benchmark).

## Inspiration

### unfurl

[unfurl](https://github.com/saket/unfurl) by [Saket Narayan](https://github.com/saket) was the first
engine behind Bookmark Me's link cards, and its approach to fetching lives on here: download a page
only up to the end of its `<head>`, so a page of hundreds of KB costs a few KB, and read the
preview from the tags found there. Like unfurl, it streams the page through jsoup's `StreamParser`,
accepts only `text/html` answers, and asks as several user agents in turn. Staggering them and
keeping the most complete page are its own.

### metascraper

[metascraper](https://github.com/microlinkhq/metascraper) by [Microlink](https://microlink.io), a
Node.js library that gets metadata out of any web page, shapes how this library picks each value:

- Every field has an ordered list of places to look (Open Graph, Twitter cards, JSON-LD, plain meta
  tags and so on), and the first value that passes cleaning wins. Those orders and selectors
  follow metascraper's rules, minus the ones that read the page's body.
- Sites that need special handling get their own rules, which run before the generic ones.
- Junk is turned away early: tracking pixels, videos posing as images, blank or placeholder text.

It isn't a port of either. metascraper works on a whole page that's handed to it; link-preview
fetches the page itself, reads only its `<head>`, and is written for Kotlin and OkHttp from the
start, so its cleaning and URL handling are its own.

## License

```
Copyright 2026 mohannedabuhassira

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

   http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```
