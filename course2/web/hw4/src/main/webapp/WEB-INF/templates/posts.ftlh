<#import "./common.ftlh" as c>

<@c.page>
    <#assign p = ""/>
    <#if user_id?? && user_id?is_number>
        <#assign p = c.listFindBy(posts, "userId", user_id)!/>
    </#if>

    <#if p?has_content>
        <@c.displayPosts p/>
    <#else>
        <div class="status-code">404</div>
        <div class="info">User posts not found</div>
    </#if>
</@c.page>