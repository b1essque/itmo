<#import "commons.ftlh" as c>

<@c.page>
    <div id="articles-container"></div>

    <template id="article-template">
        <article>
            <div class="title"></div>
            <div class="information"></div>
            <div class="body"></div>
            <div class="footer">
                <div class="left">
                    <span class="positive-score">+0</span>
                </div>
                <div class="right">
                    <img src="/img/comments_16x16.png" alt="comments">
                    <span class="comments-count">0</span>
                    <img src="/img/date_16x16.png" alt="date">
                    <span class="date"></span>
                </div>
            </div>
        </article>
    </template>
    <div class="articles">
        <div class="noData">Loading...</div>
    </div>

    <script>
        $(function () {
            const $noData = $(".articles .noData");

            ajax({
                data: { action: "findAll" },
                success: function (response) {
                    if (response["articles"] && response["articles"].length === 0) {
                        $noData.text("No articles");
                        return;
                    }

                    response["articles"].forEach(function(article) {
                        $noData.hide();

                        const $art = $($("template").prop("content")).clone();
                        $art.find(".title").text(article["title"]);

                        const author = article["author"];
                        const authorLogin = author ? author["login"] : "Unknown";
                        $art.find(".information").text("By " + authorLogin);

                        const text = article["text"] || "";
                        $art.find(".body").html("<p>" + text.replaceAll("\n", "</p><p>") + "</p>");

                        if (article["creationTime"]) {
                            const date = new Date(article["creationTime"]);
                            const dateStr = date.toLocaleDateString() + " " + date.toLocaleTimeString();
                            $art.find(".date").text(dateStr);
                        }

                        $(".articles").append($art);
                    });
                }
            });
        });
    </script>
</@c.page>