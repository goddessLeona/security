package com.example.ProjectSpringBoot;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class CustomErrorController implements ErrorController {

    private static final Logger logger = LoggerFactory.getLogger(CustomErrorController.class);

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request){

        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        Object uri = request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI);
        Object exception = request.getAttribute(RequestDispatcher.ERROR_EXCEPTION);

        if(status != null){
            int statusCode = Integer.parseInt(status.toString());

            if (statusCode== HttpStatus.NOT_FOUND.value()){

                logger.info("event=not_found status=404 ip={} uri={}",
                        request.getRemoteAddr(),
                        uri);
                return "redirect:/error/404.html";

            } else if (statusCode== HttpStatus.INTERNAL_SERVER_ERROR.value()) {

                logger.error("event=server_error status=500 ip={} uri={} exception={}",
                        request.getRemoteAddr(),
                        uri,
                        exception);

                return "redirect/error/500.html";
            }
        }
        return "/error/default";
    }

}
