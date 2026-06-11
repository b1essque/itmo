<#macro page>
    <!DOCTYPE html>
    <html lang="ru">
    <head>
        <meta charset="UTF-8">
        <title>Codeforces</title>
        <link rel="stylesheet" href="/css/normalize.css">
        <link rel="stylesheet" href="/css/style.css">
        <link rel="icon" href="/favicon.ico">
    </head>
    <body>
    <@header/>
    <div class="middle">
        <@sidebar/>
        <main>
            <#nested/>
        </main>
    </div>
    <@footer/>
    </body>
    </html>
</#macro>

<#macro header>
    <header>
        <a href="#" class="logo"><img alt="Codeforces" title="Codeforces"
                                      src="/img/codeforces-logo-with-telegram.png"></a>
        <div class="languages">
            <a href="#"><img alt="In English" title="In English"
                             src="/img/gb.png"></a>
            <a href="#"><img alt="In Russian" title="In Russian"
                             src="/img/ru.png"></a>
        </div>
        <div class="enter-or-register-box">
            <#if user??>
                <@userlink user user.name true/>
                |
                <a href="/logout">Logout</a>
            <#else>
                <a href="/enter">Enter</a>
                |
                <a href="/register">Register</a>
            </#if>
        </div>
        <nav>
            <#assign items=[
            {"href": "/index", "name": "Home"},
            {"href": "/misc/help", "name": "Help"},
            {"href": "/contests", "name": "Contests"},
            {"href": "/users", "name": "Users"}
            ]/>
            <ul>
                <#list items as item>
                    <li>
                        <a href="${item.href}"
                                <#if link??>
                            <#if link == item.href>class="current-item"</#if>
                                </#if>>
                            ${item.name}
                        </a>
                    </li>
                </#list>
            </ul>
        </nav>
    </header>
</#macro>

<#macro sidebar>
    <aside>
        <#list posts as post>
            <section>
                <div class="header">Post ${post.id}</div>
                <div class="body"><@trim post/></div>
                <div class="footer"><@postlink post/></div>
            </section>
        </#list>
    </aside>
</#macro>

<#macro footer>
    <footer>
        2010-2021 &copy; by Mike Mirzayanov
    </footer>
</#macro>

<#macro trim post needTrim=true>
    <#assign text = post.text/>
    <#if needTrim && text?length gt 350>
        ${text?substring(0, 350)}...
    <#else>
        ${text}
    </#if>
</#macro>

<#macro displayPost post needTrim=true>
    <#assign author = findBy(users, "id", post.userId)>
    <#if author??>
        <#assign authorName = author.name>
    <#else>
        <#assign authorName = "No such user">
    </#if>

    <article>
        <div class="title">
            <@postlink post post.title/>
        </div>
        <div class="information">
            By <@userlink author authorName/>
        </div>
        <div class="body">
            <@trim post needTrim/>
        </div>
    </article>
</#macro>

<#macro displayPosts posts>
    <#list posts?reverse as post>
        <@displayPost post/>
    </#list>
</#macro>

<#macro userlink user text=user.name nameOnly=false>
<#-- @ftlvariable name="user" type="ru.itmo.web.hw4.model.User" -->
    <#if !nameOnly>
        <a href="/user?handle=${user.handle}" style="color: ${user.color}" class="user-handle">
            ${text}
        </a>
    <#else>
        <a href="/user?handle=${user.handle}">
            ${text}
        </a>
    </#if>
</#macro>

<#macro postlink post text="View all">
    <a href="/post?post_id=${post.id}">${text}</a>
</#macro>

<#macro userPostslink user text>
    <a href="/posts?user_id=${user.id}">${text}</a>
</#macro>

<#function findBy items key value>
    <#list items as item>
        <#if item[key] == value>
            <#return item/>
        </#if>
    </#list>
    <#return null/>
</#function>

<#function postsCount user>
    <#return posts?filter(post -> post.userId == user.id)?size/>
</#function>

<#function listFindBy items key value>
    <#return items?filter(item -> item[key] == value)/>
</#function>