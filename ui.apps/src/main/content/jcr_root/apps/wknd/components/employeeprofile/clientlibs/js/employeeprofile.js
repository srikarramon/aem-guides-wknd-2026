(function() {
    "use strict";
    
    // Employee Profile component initialization
    var init = function() {
        var profiles = document.querySelectorAll('.cmp-employeeprofile');
        
        profiles.forEach(function(profile) {
            // Add any interactive logic here if needed
            // For now, it just ensures the component is loaded
            console.log('Employee Profile component initialized:', profile);
        });
    };
    
    if (document.readyState !== "loading") {
        init();
    } else {
        document.addEventListener("DOMContentLoaded", init);
    }
})();
