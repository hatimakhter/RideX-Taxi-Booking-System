package com.akhterhunt.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import org.springframework.web.servlet.ModelAndView;

@ControllerAdvice(annotations = Controller.class)
public class GlobalExceptionHandler {

    private static final Logger logger =
            LoggerFactory.getLogger(
                    GlobalExceptionHandler.class);


    /* =====================================
       COMMON ERROR PAGE BUILDER
    ===================================== */

    private ModelAndView buildErrorPage(

            HttpStatus status,

            String title,

            String message) {

        ModelAndView modelAndView =
                new ModelAndView("error/custom-error");

        modelAndView.setStatus(status);

        modelAndView.addObject(
                "status",
                status.value());

        modelAndView.addObject(
                "errorTitle",
                title);

        modelAndView.addObject(
                "errorMessage",
                message);

        return modelAndView;
    }


    /* =====================================
       RESOURCE NOT FOUND - 404
    ===================================== */

    @ExceptionHandler(ResourceNotFoundException.class)
    public ModelAndView handleResourceNotFound(

            ResourceNotFoundException exception) {

        logger.warn("Requested resource not found");

        return buildErrorPage(

                HttpStatus.NOT_FOUND,

                "Resource Not Found",

                exception.getMessage() != null

                    ? exception.getMessage()

                    : "Requested resource was not found"
        );
    }


    /* =====================================
       BAD REQUEST - 400
    ===================================== */

    @ExceptionHandler(BadRequestException.class)
    public ModelAndView handleBadRequest(

            BadRequestException exception) {

        logger.warn("Invalid application request");

        return buildErrorPage(

                HttpStatus.BAD_REQUEST,

                "Bad Request",

                exception.getMessage() != null

                    ? exception.getMessage()

                    : "Invalid request"
        );
    }


    /* =====================================
       ACCESS DENIED - 403
    ===================================== */

    @ExceptionHandler(UnauthorizedActionException.class)
    public ModelAndView handleUnauthorizedAction(

            UnauthorizedActionException exception) {

        logger.warn("Unauthorized action attempted");

        return buildErrorPage(

                HttpStatus.FORBIDDEN,

                "Access Denied",

                "You do not have permission to perform this action."
        );
    }

}