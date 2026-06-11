<#import "commons.ftlh" as c>
<#import "/spring.ftl" as spring>

<@c.page>
    <#if userNotFound?? && userNotFound>
        <div class="message">
            No such user
        </div>
    <#else>
        <div class="user-profile">
            <div class="caption">User Profile</div>
            <div class="profile-info">
                <div class="field">
                    <div class="name">Id:</div>
                    <div class="value">${userProfile.id}</div>
                </div>
                <div class="field">
                    <div class="name">Login:</div>
                    <div class="value">${userProfile.login}</div>
                </div>
                <div class="field">
                    <div class="name">Created:</div>
                    <div class="value">${userProfile.creationTime}</div>
                </div>
            </div>
        </div>
    </#if>
</@c.page>