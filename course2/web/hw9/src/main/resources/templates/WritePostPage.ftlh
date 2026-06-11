<#-- @ftlvariable name="postForm" type="ru.itmo.wp.form.PostForm" -->
<#import "commons.ftlh" as c>
<#import "/spring.ftl" as spring/>

<@c.page>
    <div class="form">
        <div class="header">Write Post</div>
        <div class="body">
            <form method="post" action="/writePost">
                <@spring.bind "postForm"/>
                <div class="field">
                    <div class="name">
                        <label for="title">Title</label>
                    </div>
                    <div class="value">
                        <@spring.formInput "postForm.title" "id='title' autofocus required"/>
                    </div>
                    <@c.error "postForm.title"/>
                </div>
                <div class="field">
                    <div class="name">
                        <label for="text">Text</label>
                    </div>
                    <div class="value">
                        <@spring.formTextarea "postForm.text" "id='text' rows='10' required"/>
                    </div>
                    <@c.error "postForm.text"/>
                </div>
                <div class="field">
                    <div class="name">
                        <label for="tags">Tags (separated by spaces)</label>
                    </div>
                    <div class="value">
                        <@spring.formInput "postForm.tags" "id='tags' placeholder='Tag1 Tag2 Tag3'"/>
                    </div>
                    <@c.error "postForm.tags"/>
                </div>
                <div class="button-field">
                    <input type="submit" value="Write">
                </div>
            </form>
        </div>
    </div>
</@c.page>