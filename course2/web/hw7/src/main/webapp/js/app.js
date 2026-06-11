window.notify = function (message) {
    $.notify(message, {
        position: "right bottom",
        className: "success"
    });
}

window.ajax = function(options) {
    const defaults = {
        type: "POST",
        url: "",
        dataType: "json"
    };

    const settings = $.extend({}, defaults, options);

    const originalSuccess = settings.success;
    settings.success = function(response) {
        if (response["redirect"]) {
            location.href = response["redirect"];
        } else if (originalSuccess) {
            originalSuccess(response);
        }
    };

    $.ajax(settings);
}