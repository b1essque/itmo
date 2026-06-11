<#-- @ftlvariable name="talks" type="java.util.List<ru.itmo.wp.model.domain.Talk>" -->
<#-- @ftlvariable name="users" type="java.util.List<ru.itmo.wp.model.domain.User>" -->
<#-- @ftlvariable name="targetUserId" type="java.lang.String" -->
<#import "commons.ftlh" as c>

<@c.page>
    <div class="form-box">
        <div class="header">Send message</div>
        <div class="body">
            <form method="post" action="">
                <input type="hidden" name="action" value="send"/>
                <div class="field">
                    <div class="name">
                        <label for="targetUserId">To</label>
                    </div>
                    <div class="value">
                        <select id="targetUserId" name="targetUserId">
                            <option value="">Choose user</option>
                            <#list users as targetUser>
                                <#if user.id != targetUser.id>
                                    <option value="${targetUser.id}" ${(targetUserId! == targetUser.id?string)?then('selected', '')}>${targetUser.login}</option>
                                </#if>
                            </#list>
                        </select>
                    </div>
                </div>
                <div class="field">
                    <div class="name">
                        <label for="text">Text</label>
                    </div>
                    <div class="value">
                        <textarea id="text" name="text" rows="5">${text!}</textarea>
                    </div>
                </div>
                <#if error??>
                    <div class="error">
                        ${error}
                    </div>
                </#if>
                <div class="button-field">
                    <input type="submit" value="Send">
                </div>
            </form>
        </div>
    </div>

    <div class="datatable">
        <div class="caption">Talks</div>
        <table>
            <thead>
            <tr>
                <th>Id</th>
                <th>From</th>
                <th>To</th>
                <th>Text</th>
                <th>Created</th>
            </tr>
            </thead>
            <tbody>
            <#list talks as talk>
                <tr>
                    <td>${talk.id}</td>
                    <td>${talk.sourceUser.login}</td>
                    <td>${talk.targetUser.login}</td>
                    <td>${talk.text}</td>
                    <td>${talk.creationTime}</td>
                </tr>
            </#list>
            </tbody>
        </table>
    </div>
</@c.page>