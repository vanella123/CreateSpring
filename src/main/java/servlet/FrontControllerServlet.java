package servlet;
import java.io.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import java.util.*;
import annotation.Auth;
import annotation.ApiRest;
import annotation.Controller;
import utils.UrlMethod;
import utils.UrlMethodMapping;
import utils.Utils;
import listener.FrameworkContextListener;
@WebServlet("/")
@MultipartConfig
public class FrontControllerServlet extends HttpServlet {
    private List<String> listClass;
    private Map<UrlMethod, UrlMethodMapping> mapping;
    private Utils utils;
    private String authSessionAttribute;

    @Override
    public void init() throws ServletException {
        utils = new Utils(getServletContext());
        mapping = (Map<UrlMethod, UrlMethodMapping>) getServletContext().getAttribute("routes");
        boolean authRequired = mapping != null && mapping.values().stream()
                .anyMatch(route -> route.getMethod().isAnnotationPresent(Auth.class));
        if (authRequired) {
            authSessionAttribute = getServletConfig().getInitParameter("auth");
            if (authSessionAttribute == null || authSessionAttribute.isBlank()) {
                throw new ServletException(
                        "Le paramètre init-param 'auth.session.attribute' est requis pour les routes @Auth.");
            }
            authSessionAttribute = authSessionAttribute.trim();
        }
    }

    protected void processRequest(HttpServletRequest request, HttpServletResponse response) 
        throws ServletException, IOException {
        try {
            response.setContentType("text/html;charset=UTF-8");
            String requestURI = request.getServletPath();
            String httpMethod = request.getMethod();

            UrlMethod urlKey = new UrlMethod(requestURI, httpMethod);

            // Si la route existe, on traite. Sinon, on affiche le dashboard.
            if (mapping != null && mapping.containsKey(urlKey)) {
                UrlMethodMapping routeMapping = mapping.get(urlKey);

                if (routeMapping.getMethod().isAnnotationPresent(Auth.class)
                        && !isAuthenticated(request)) {
                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Authentification requise.");
                    return;
                }

                // Étape A : Exécuter le contrôleur
                Object result = utils.executeController(routeMapping, request, response);
                
                // Étape B : Traiter et afficher le résultat
                utils.handleResult(result, routeMapping, request, response);
            } else {
                utils.showDashboard(request, response, requestURI , mapping);
            }
        
        } catch (Exception e) {
            utils.handleError(response, e);
        }
    } 

    private boolean isAuthenticated(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }

        Object authentication = session.getAttribute(authSessionAttribute);
        if (authentication == null || Boolean.FALSE.equals(authentication)) {
            return false;
        }
        return !(authentication instanceof String value) || !value.isBlank();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }
} 