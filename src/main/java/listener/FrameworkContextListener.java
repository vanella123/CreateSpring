package listener;

import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import db.* ; 
import utils.* ; 
import java.util.logging.Logger;;
 
@WebListener
public class FrameworkContextListener implements ServletContextListener {
    private static final Logger LOGGER = Logger.getLogger(FrameworkContextListener.class.getName());
    private static final String CONFIG_FILE = "application.properties";
    @Override
    public void contextInitialized(ServletContextEvent sce) {

        ServletContext context = sce.getServletContext();

        Map<UrlMethod, UrlMethodMapping> routes = new HashMap<>();

        try {
            // 1. Enregistrement des routes
            Utils utils = new Utils(context);
            utils.buildRoutingTable(routes, annotation.Controller.class);
            context.setAttribute("routes", routes);
            LOGGER.info("[Framework] Initialisation réussie ! " + routes.size() + " route(s) détectée(s).");

            // 2. Chargement unique de la configuration BDD via ta classe DatabaseConfig
            DatabaseConfig dbConfig = new DatabaseConfig(CONFIG_FILE);

            context.setAttribute("dbConfig", dbConfig);
            LOGGER.info("[Framework] Configuration JDBC chargée pour : " + dbConfig.getUrl());

        } catch (Exception e) {
            throw new RuntimeException("Erreur critique lors de l'initialisation du Framework : " + e.getMessage(), e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        LOGGER.info("[Framework] Arrêt du contexte applicatif.");
    }
}
