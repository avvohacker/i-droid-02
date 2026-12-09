---
layout: default
title: Search
---

# Search


Measures on this page: 1 with source (fonte), 0 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

Search the whole site by word or phrase. The search runs in your browser; no external service is used.

<div id="search-app">
  <p>
    <input id="search-query" type="search" placeholder="Search…" autocomplete="off" style="width: 100%; max-width: 40rem; padding: 0.5rem; font-size: 1rem;">
  </p>
  <p id="search-filters">
    <button type="button" data-area="all" class="search-filter active">All</button>
    <button type="button" data-area="montaggio">Montaggio</button>
    <button type="button" data-area="hardware">Hardware</button>
    <button type="button" data-area="ricambi">Ricambi</button>
    <button type="button" data-area="software">Software</button>
    <button type="button" data-area="ricerca">Ricerca</button>
    <button type="button" data-area="dati">Dati</button>
  </p>
  <p id="search-status" class="search-status">Type at least two characters.</p>
  <ol id="search-results" class="search-results"></ol>
</div>

<style>
  .search-filter { margin: 0.25rem 0.25rem 0.25rem 0; padding: 0.3rem 0.6rem; border: 1px solid #595959; background: #f4f6f8; cursor: pointer; }
  .search-filter.active { background: #2b3a4b; color: #ffffff; }
  .search-status { color: #445; }
  .search-results { list-style: none; padding-left: 0; }
  .search-results li { margin-bottom: 1rem; padding-bottom: 1rem; border-bottom: 1px solid #dde2e8; }
  .search-results a { font-weight: bold; }
  .search-snippet { color: #333; }
  .search-snippet mark { background: #fff3a3; padding: 0 0.1em; }
  .search-meta { color: #667; font-size: 0.9rem; }
</style>

<script>
(function () {
  var INDEX_URL = "data/search-index.json";
  var MIN_CHARS = 2;
  var index = null;
  var activeArea = "all";

  var queryInput = document.getElementById("search-query");
  var statusEl = document.getElementById("search-status");
  var resultsEl = document.getElementById("search-results");
  var filterButtons = document.querySelectorAll(".search-filter");

  function escapeHtml(value) {
    return String(value)
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;");
  }

  function highlight(text, terms) {
    var out = escapeHtml(text);
    terms.forEach(function (term) {
      if (!term) return;
      var re = new RegExp("(" + term.replace(/[.*+?^${}()|[\]\\]/g, "\\$&") + ")", "gi");
      out = out.replace(re, "<mark>$1</mark>");
    });
    return out;
  }

  function snippetFor(text, terms) {
    var lower = text.toLowerCase();
    var pos = -1;
    terms.forEach(function (term) {
      if (pos === -1) {
        var i = lower.indexOf(term.toLowerCase());
        if (i !== -1) pos = i;
      }
    });
    if (pos === -1) pos = 0;
    var start = Math.max(0, pos - 80);
    var end = Math.min(text.length, pos + 120);
    var prefix = start > 0 ? "…" : "";
    var suffix = end < text.length ? "…" : "";
    return prefix + text.slice(start, end) + suffix;
  }

  function runSearch() {
    if (!index) {
      statusEl.textContent = "Loading index…";
      return;
    }
    var query = queryInput.value.trim();
    var terms = query.toLowerCase().split(/\s+/).filter(Boolean);
    if (query.length < MIN_CHARS) {
      statusEl.textContent = "Type at least two characters.";
      resultsEl.innerHTML = "";
      return;
    }
    var matches = index.filter(function (record) {
      if (activeArea !== "all" && record.area !== activeArea) return false;
      var haystack = (record.title + " " + record.text).toLowerCase();
      return terms.every(function (term) { return haystack.indexOf(term) !== -1; });
    });

    statusEl.textContent = matches.length + " result" + (matches.length === 1 ? "" : "s") + ".";
    if (matches.length === 0) {
      resultsEl.innerHTML = "<li>No results.</li>";
      return;
    }
    resultsEl.innerHTML = matches.map(function (record) {
      var url = record.page + (record.anchor ? "#" + record.anchor : "");
      var snip = highlight(snippetFor(record.text, terms), terms);
      return "<li>" +
        "<a href=\"" + escapeHtml(url) + "\">" + escapeHtml(record.title) + "</a>" +
        " <span class=\"search-meta\">(" + escapeHtml(record.page) + ", " + escapeHtml(record.area) + ")</span>" +
        "<div class=\"search-snippet\">" + snip + "</div>" +
        "</li>";
    }).join("");
  }

  function setActiveArea(area) {
    activeArea = area;
    filterButtons.forEach(function (button) {
      button.classList.toggle("active", button.getAttribute("data-area") === area);
    });
    runSearch();
  }

  filterButtons.forEach(function (button) {
    button.addEventListener("click", function () {
      setActiveArea(button.getAttribute("data-area"));
    });
  });

  queryInput.addEventListener("input", runSearch);

  fetch(INDEX_URL)
    .then(function (response) { return response.json(); })
    .then(function (data) {
      index = data;
      statusEl.textContent = "Index loaded: " + index.length + " sections. Type at least two characters.";
      runSearch();
    })
    .catch(function (error) {
      statusEl.textContent = "Could not load the search index.";
      console.error(error);
    });
})();
</script>
