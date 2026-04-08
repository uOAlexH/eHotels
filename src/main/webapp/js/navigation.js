function showPage(name) {
    // Hide all pages
    var pages = document.querySelectorAll('.page');
    for (var i = 0; i < pages.length; i++) {
        pages[i].classList.remove('active');
    }
    // Show the one we want
    document.getElementById('page-' + name).classList.add('active');
}
