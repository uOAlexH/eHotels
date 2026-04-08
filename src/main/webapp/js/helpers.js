// Builds a URL query string, skipping empty values.
// Example: buildParams({city: "Toronto", price: ""})
//   returns "?city=Toronto"
function buildParams(obj) {
    var parts = [];
    for (var key in obj) {
        if (obj[key] !== '' && obj[key] !== null && obj[key] !== undefined) {
            parts.push(key + '=' + encodeURIComponent(obj[key]));
        }
    }
    return parts.length > 0 ? '?' + parts.join('&') : '';
}

// Shows a message (green for success, red for error)
function showMsg(elementId, text, isError) {
    var el = document.getElementById(elementId);
    el.innerHTML = text;
    el.className = isError ? 'msg-error' : 'msg-success';
}
