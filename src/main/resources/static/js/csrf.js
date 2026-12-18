"use strict";


// ==========================================
// RIDEX - CENTRALIZED SECURE FETCH
// ==========================================

window.secureFetch = async function (

    url,

    options = {}

) {


    // ==================================
    // VALIDATE REQUEST URL
    // ==================================

    const requestUrl = new URL(

        url,

        window.location.href
    );


    // Block External Requests

    if (requestUrl.origin !==
        window.location.origin) {

        throw new Error(

            "External requests are not allowed."
        );
    }


    // ==================================
    // REQUEST METHOD
    // ==================================

    const method = String(

        options.method || "GET"

    ).toUpperCase();


    // ==================================
    // REQUEST HEADERS
    // ==================================

    const headers = new Headers(

        options.headers || {}
    );


    // Default Accept Header

    if (!headers.has("Accept")) {

        headers.set(

            "Accept",

            "application/json"
        );
    }


    // ==================================
    // SAFE HTTP METHODS
    // ==================================

    const safeMethods = [

        "GET",

        "HEAD",

        "OPTIONS",

        "TRACE"
    ];


    // ==================================
    // ADD CSRF TOKEN
    // ==================================

    if (!safeMethods.includes(method)) {


        // Read CSRF Token From Meta Tag

        const csrfToken = document.querySelector(

            'meta[name="_csrf"]'

        )?.content;


        // Read CSRF Header Name

        const csrfHeader = document.querySelector(

            'meta[name="_csrf_header"]'

        )?.content;


        // Validate CSRF Configuration

        if (!csrfToken || !csrfHeader) {

            throw new Error(

                "Security token missing. Reload the page."
            );
        }


        // Add CSRF Header To Request

        headers.set(

            csrfHeader,

            csrfToken
        );
    }


    // ==================================
    // SEND SECURE REQUEST
    // ==================================

    const response = await fetch(

        requestUrl.toString(),

        {

            ...options,

            method: method,

            headers: headers,

            credentials: "same-origin",

            redirect: "error"
        }
    );


    // ==================================
    // SESSION EXPIRED
    // ==================================

    if (response.status === 401) {

        throw new Error(

            "Session expired. Please login again."
        );
    }


    // ==================================
    // ACCESS DENIED
    // ==================================

    if (response.status === 403) {

        throw new Error(

            "Access denied or invalid security token. Reload the page."
        );
    }


    // ==================================
    // RETURN SERVER RESPONSE
    // ==================================

    return response;

};