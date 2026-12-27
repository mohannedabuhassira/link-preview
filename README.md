# link-preview

A lightweight Kotlin library that reads a link's metadata (title, description, image, author,
site name, date, logo and language) from the page's `<head>`, which it downloads and nothing more.
Sites like X, YouTube, Reddit, Instagram, TikTok, Facebook and Spotify get rules of their own.

```kotlin
implementation("io.github.mohannedabuhassira:link-preview:0.1.0-SNAPSHOT")
```

It isn't published yet: see [Publishing locally](#publishing-locally).

## Usage

```kotlin
val linkPreview = LinkPreview()
val metadata = linkPreview.scrape("https://www.youtube.com/watch?v=dQw4w9WgXcQ")
println(metadata)

// Metadata(
//   url = "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
//   title = "Rick Astley - Never Gonna Give You Up (Official Video) (4K Remaster)",
//   description = "The official video for “Never Gonna Give You Up” by Rick Astley.…",
//   imageUrl = "https://img.youtube.com/vi/dQw4w9WgXcQ/maxresdefault.jpg",
//   siteName = "YouTube",
//   author = null,
//   date = null,
//   logoUrl = null,
//   language = "en"
// )
```

`scrape` is a suspend function that's safe to call from the main thread, and it never throws for
a failed request: fields the page doesn't have are null, and a page that can't be fetched still
gives its URL.

| Field | What it is |
| --- | --- |
| `url` | The page's own URL (og:url, canonical link), else the URL after redirects |
| `title` | The page's title, e.g. its og:title or `<title>` |
| `description` | A short summary of the page, e.g. its og:description |
| `imageUrl` | An absolute image URL. It isn't checked to load: let your image loader handle one that fails |
| `siteName` | The site's name, e.g. "The Verge" or "YouTube" |
| `author` | Who wrote or posted it; several authors are joined, as in "Jane Doe and John Roe" |
| `date` | When the page was last updated, else published, as ISO 8601 |
| `logoUrl` | An absolute URL of the site's logo, else its touch icon or favicon |
| `language` | An ISO 639-1 code, e.g. "en" |

## Options

Every option has a default, so `LinkPreview()` is enough to start:

```kotlin
val linkPreview = LinkPreview(
    httpClient = okHttpClient,
    userAgents = UserAgents.DEFAULT + "MyBot/1.0",
    cacheSize = 100,
    logger = LinkPreviewLogger.PRINT
)
```

- **`httpClient`**: used for every request. Pass your app's own `OkHttpClient` to share its
  connections, cache and interceptors; redirects are followed as it's configured to.
- **`userAgents`**: the user agents pages are asked as, in order. Sites answer each one
  differently, so the first page with a title, description and image wins, else the one with the
  most of them. `UserAgents.DEFAULT` is Slackbot, WhatsApp, Chrome on Android and
  `LinkPreview/1.0`. Add your own after them: leaving the defaults out can make previews less
  complete.
- **`cacheSize`**: how many URLs' metadata is kept in memory, each for a day after it was last
  used. Metadata without a title isn't kept, so a page that failed is tried again. `0` turns the
  cache off.
- **`logger`**: receives what's done for each link: each user agent's answer, failed requests and
  cache hits. `LinkPreviewLogger.NONE` by default; `LinkPreviewLogger.PRINT` prints to standard
  output, or pass your own, e.g. `LinkPreviewLogger { message, error -> Timber.d(error, message) }`.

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

Where it differs on purpose:

- A site name guessed from the page's title is kept only when it names the page's domain, and
  more separators count ("—", "·" and others, not just "-" and "|").
- A page without a declared logo gets its touch icon or favicon, the biggest one it links to, with
  no extra requests to check that it loads.
- Site rules that read the page's body are left out too, and Spotify is read from its page rather
  than from an extra request to its embed page.
- Quotes are kept as the page wrote them, with no smart quotes.
- A date without an offset is read as UTC, and written or relative dates like "3 hours ago" aren't
  read at all.

It isn't a port of either. metascraper works on a whole page that's handed to it; link-preview
fetches the page itself, reads only its `<head>`, and is written for Kotlin and OkHttp from the
start, so its cleaning and URL handling are its own.

## Publishing locally

```sh
./scripts/publish-local.sh
```

This runs the tests and publishes `io.github.mohannedabuhassira:link-preview:<VERSION_NAME>` (see
`gradle.properties`) to `~/.m2`. An app uses it by adding `mavenLocal()` to its repositories and
depending on that coordinate.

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
