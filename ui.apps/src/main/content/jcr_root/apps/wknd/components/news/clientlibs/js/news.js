(function() {
    "use strict";

    function fetchNews(container) {
        var query = container.getAttribute("data-query");
        if (!query) {
            query = "business"; // fallback
        }

        var url = "/bin/wknd/news?q=" + encodeURIComponent(query);
        
        fetch(url)
            .then(function(response) {
                if (!response.ok) {
                    throw new Error("Network response was not ok");
                }
                return response.json();
            })
            .then(function(data) {
                renderNews(container, data);
            })
            .catch(function(error) {
                console.error("Error fetching news:", error);
                container.innerHTML = "<div class='cmp-news__error'>Failed to load news.</div>";
            });
    }

    function renderNews(container, data) {
        if (!data || !data.results || data.results.length === 0) {
            container.innerHTML = "<div class='cmp-news__empty'>No news articles found.</div>";
            return;
        }

        var html = "<div class='cmp-news__grid'>";
        data.results.forEach(function(article) {
            // NewsData.io returns title, description, link, image_url, pubDate, etc.
            var title = article.title || "No Title";
            var link = article.link || "#";
            var description = article.description ? article.description.substring(0, 150) + "..." : "";
            var imageUrl = article.image_url || "https://via.placeholder.com/300x150?text=News";

            html += "<div class='cmp-news__card'>";
            html += "<img class='cmp-news__card-image' src='" + imageUrl + "' alt='News Image' onerror='this.src=\"https://via.placeholder.com/300x150?text=News\"'/>";
            html += "<div class='cmp-news__card-content'>";
            html += "<h3 class='cmp-news__card-title'><a href='" + link + "' target='_blank'>" + title + "</a></h3>";
            html += "<p class='cmp-news__card-desc'>" + description + "</p>";
            html += "</div></div>";
        });
        html += "</div>";

        container.innerHTML = html;
    }

    var init = function() {
        var newsContainers = document.querySelectorAll(".cmp-news");
        newsContainers.forEach(function(container) {
            fetchNews(container);
        });
    };

    if (document.readyState !== "loading") {
        init();
    } else {
        document.addEventListener("DOMContentLoaded", init);
    }
})();
