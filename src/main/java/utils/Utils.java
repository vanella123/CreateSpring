package utils;

import annotation.ApiRest;
import annotation.UrlMapping;
import entity.ModelAndView;
import entity.MySession;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import org.reflections.Reflections;
import org.reflections.scanners.Scanners;
public class Utils {
    private static final ObjectMapper JSON_MAPPER = new ObjectMapper();
    private ServletContext servletContext;
    private final Map<Class<?>, Object> controllerInstances = new HashMap<>();

    public Utils(ServletContext servletContext) {
        this.servletContext = servletContext;
    }
    public Utils() {
    }

    // Retourne la liste des classes (Class<?>) directement pour faciliter la réflexion
    public List<Class<?>> getListClass(Class<?> annotationController) {
        List<Class<?>> listClass = new ArrayList<>();
        
        // Récupération dynamique du package grâce au paramètre d'initialisation global !
        String namePackage = servletContext.getInitParameter("package.controller");
        
        if (namePackage == null || namePackage.trim().isEmpty()) {
            throw new RuntimeException("Le paramètre 'package.controller' n'est pas configuré dans le web.xml !");
        }
        
        Reflections reflections = new Reflections(namePackage);
        Set<Class<?>> classes = reflections.get(Scanners.TypesAnnotated.with(annotationController).asClass());
        
        for (Class<?> cls : classes) {
            listClass.add(cls);
        }
        return listClass;
    }

    public List<String> getListMethod(List<String> listeClasse, String requestURI) {
        boolean routeTrouvee = false; 
        List<String> response = new ArrayList<>();
        response.add("RequestURI : " + requestURI); 
        
        try {
            for (String className : listeClasse) {
                Class<?> clazz = Class.forName(className);
                
                if (clazz.isAnnotationPresent(annotation.Controller.class)) {
                    Method[] methods = clazz.getDeclaredMethods();
                    
                    for (Method method : methods) { 
                        if (method.isAnnotationPresent(annotation.UrlMapping.class)) {
                            annotation.UrlMapping getMapping = method.getAnnotation(annotation.UrlMapping.class);
                            
                            if (getMapping.url().equals(requestURI)) {
                                routeTrouvee = true;
                                response.add("URL : " + requestURI + " | CONTROLLER : " + className + " | METHODE : " + method.getName());
                            }
                        }
                    }
                }
            }
            if (!routeTrouvee) {
                response.add("Erreur 404 : Aucune méthode ne correspond à l'URL " + requestURI);
                response.add("Voici la liste des routes disponibles dans l'application : ");
                
                for (String className : listeClasse) {
                    Class<?> clazz = Class.forName(className);
                    if (clazz.isAnnotationPresent(annotation.Controller.class)) {
                        for (Method method : clazz.getDeclaredMethods()) {
                            if (method.isAnnotationPresent(annotation.UrlMapping.class)) {
                                annotation.UrlMapping getMapping = method.getAnnotation(annotation.UrlMapping.class);
                                response.add("👉 URL : " + getMapping.url() + " | CONTROLLER : " + className + " | METHODE : " + method.getName());
                            }
                        }
                    }
                }
            }
            return response;
        } catch (Exception e) {
            e.printStackTrace();  
            return null; 
        }     
    }
    
    public void buildRoutingTable(Map<UrlMethod, UrlMethodMapping> routes, Class<?> annotationController) {
        
        // 1. On récupère directement les classes de contrôleurs
        List<Class<?>> controllers = getListClass(annotationController);

        for (Class<?> controller : controllers) {
            // getDeclaredMethods() évite de récupérer les méthodes héritées d'Object (comme getClass, hashCode, etc.)
            for (Method method : controller.getDeclaredMethods()) {

                if (!method.isAnnotationPresent(UrlMapping.class)) {
                    continue;
                }

                String url = method.getAnnotation(UrlMapping.class).url();
                String httpMethod = method.getAnnotation(UrlMapping.class).method().toUpperCase();

                UrlMethod urlMethod = new UrlMethod(url, httpMethod);

                // Instanciation de ton mapping en lui passant la classe et la méthode dans le constructeur !
                UrlMethodMapping mapping = new UrlMethodMapping(controller, method);

                // Gestion des doublons de route
                if (routes.containsKey(urlMethod)) {
                    throw new RuntimeException(
                            "Erreur de routage : Route dupliquée détectée -> " + url + " [" + httpMethod + "]");
                }

                routes.put(urlMethod, mapping);
            }
        }

    } 
     public Map<UrlMethod, UrlMethodMapping> mappingMethodUrl(Class<?> annotationController) throws Exception {
        Map<UrlMethod, UrlMethodMapping> mapping = new HashMap<>();
        String namePackage = servletContext.getInitParameter("package.controller");
        Reflections reflections = new Reflections(namePackage);
        // 2. Extraire toutes les classes annotées par @MaSuperAnnotation
        Set<Class<?>> classes = reflections.get(Scanners.TypesAnnotated.with(annotationController).asClass());
        for (Class<?> cls : classes) {
            Method[] methods = cls.getDeclaredMethods();
            for (Method method : methods) {
                if (method.isAnnotationPresent(annotation.UrlMapping.class)) {
                    UrlMethodMapping urlmethodmapping = new UrlMethodMapping(cls, method) ; 
                    String url = method.getAnnotation(annotation.UrlMapping.class).url();
                    String methodType = method.getAnnotation(annotation.UrlMapping.class).method();
                    UrlMethod urlmethod = new UrlMethod(url , methodType) ;
                    if(mapping.containsKey(urlmethod)){
                        throw new Exception("Erreur de routage : L'URL [" + url + "] avec la méthode [" + methodType + "] est déjà associée à un autre contrôleur !");
                    } else{
                        mapping.put(urlmethod, urlmethodmapping); 
                    }
                }
            }
        } 
        return mapping ; 
    } 

    public String resolveView(String viewName) {
        if (viewName == null) {
            return null;
        }

        // 1. On récupère le préfixe et le suffixe du web.xml
        String prefix = servletContext.getInitParameter("view.prefix");
        String suffix = servletContext.getInitParameter("view.suffix");

        // Valeurs de secours (fallback) si ce n'est pas configuré dans le web.xml
        if (prefix == null) prefix = "/WEB-INF/views/";
        if (suffix == null) suffix = ".jsp";

        // 2. Si le chemin est déjà absolu (ex: commence par /), on le laisse tel quel
        if (viewName.startsWith("/")) {
            return viewName;
        }

        // 3. On assemble le tout
        return prefix + viewName + suffix;
    }

    public Object executeController(UrlMethodMapping routeMapping, HttpServletRequest request, HttpServletResponse response) 
            throws Exception {
        
        Object controllerInstance = getControllerInstance(routeMapping.getControllerClass());
        
        Object[] methodArguments = resolveArguments(routeMapping.getMethod(), request, response);
        Object result = routeMapping.getMethod().invoke(controllerInstance, methodArguments);
        synchronizeSession(methodArguments, request);
        return result;
    }

    private void synchronizeSession(Object[] methodArguments, HttpServletRequest request) {
        for (Object argument : methodArguments) {
            if (!(argument instanceof MySession mySession)) {
                continue;
            }

            HttpSession httpSession = request.getSession();
            Map<String, Object> attributes = mySession.getAttributes();
            for (String initialName : mySession.getInitialAttributeNames()) {
                if (!attributes.containsKey(initialName)) {
                    httpSession.removeAttribute(initialName);
                }
            }
            for (Map.Entry<String, Object> attribute : attributes.entrySet()) {
                if (attribute.getValue() == null) {
                    httpSession.removeAttribute(attribute.getKey());
                } else {
                    httpSession.setAttribute(attribute.getKey(), attribute.getValue());
                }
            }
            return;
        }
    }

    private Object getControllerInstance(Class<?> controllerClass) throws ReflectiveOperationException {
        synchronized (controllerInstances) {
            Object controllerInstance = controllerInstances.get(controllerClass);
            if (controllerInstance == null) {
                controllerInstance = controllerClass.getDeclaredConstructor().newInstance();
                controllerInstances.put(controllerClass, controllerInstance);
            }
            return controllerInstance;
        }
    }

    // Méthode utilitaire pour convertir les paramètres HTTP (String) dans les types Java courants
    private Object convertType(String value, Class<?> targetType) {
        if (value == null) {
            // Retourne la valeur par défaut si le paramètre est absent
            if (targetType.isPrimitive()) {
                if (targetType == int.class) return 0;
                if (targetType == long.class) return 0L;
                if (targetType == double.class) return 0.0;
                if (targetType == float.class) return 0.0f;
                if (targetType == short.class) return (short) 0;
                if (targetType == byte.class) return (byte) 0;
                if (targetType == char.class) return '\0';
                if (targetType == boolean.class) return false;
            }
            return null;
        }

        if (targetType == String.class) {
            return value;
        } else if (targetType == int.class || targetType == Integer.class) {
            return Integer.parseInt(value);
        } else if (targetType == long.class || targetType == Long.class) {
            return Long.parseLong(value);
        } else if (targetType == double.class || targetType == Double.class) {
            return Double.parseDouble(value);
        } else if (targetType == float.class || targetType == Float.class) {
            return Float.parseFloat(value);
        } else if (targetType == short.class || targetType == Short.class) {
            return Short.parseShort(value);
        } else if (targetType == byte.class || targetType == Byte.class) {
            return Byte.parseByte(value);
        } else if (targetType == char.class || targetType == Character.class) {
            if (value.length() != 1) {
                throw new IllegalArgumentException("Une valeur d'un seul caractère est attendue");
            }
            return value.charAt(0);
        } else if (targetType == boolean.class || targetType == Boolean.class) {
            return Boolean.parseBoolean(value);
        }

        return value;
    }


    private boolean checkType(Class<?> targetType){
        return targetType == String.class
                || targetType == int.class || targetType == Integer.class
                || targetType == long.class || targetType == Long.class
                || targetType == double.class || targetType == Double.class
                || targetType == float.class || targetType == Float.class
                || targetType == short.class || targetType == Short.class
                || targetType == byte.class || targetType == Byte.class
                || targetType == char.class || targetType == Character.class
                || targetType == boolean.class || targetType == Boolean.class;
    }
   
    public Object[] resolveArguments(Method method, HttpServletRequest request, HttpServletResponse response) {
        java.lang.reflect.Parameter[] parameters = method.getParameters();
        Object[] arguments = new Object[parameters.length];
        MySession mySession = null;
        
        for (int i = 0; i < parameters.length; i++) {
            java.lang.reflect.Parameter parameter = parameters[i];
            Class<?> paramType = parameter.getType();
            
            if (paramType == HttpServletRequest.class) {
                arguments[i] = request;
            } else if (paramType == HttpServletResponse.class) {
                arguments[i] = response;
            } else if (paramType == MySession.class) {
                if (mySession == null) {
                    mySession = loadSession(request.getSession());
                }
                arguments[i] = mySession;
            } else if (paramType == FileDetail.class) {
                arguments[i] = resolveFile(parameter.getName(), request);
            } else if (checkType(paramType)) {
                String paramValue = request.getParameter(parameter.getName());
                arguments[i] = convertType(paramValue, paramType);
            } else {
                try {
                    Object obj = paramType.getDeclaredConstructor().newInstance();
                    arguments[i] = buildObject(request, obj);
                } catch (ReflectiveOperationException e) {
                    throw new IllegalArgumentException(
                            "Impossible de construire le paramètre objet '" + parameter.getName()
                                    + "' de type " + paramType.getName(), e);
                }
            }
        }
        return arguments;
    }

    private MySession loadSession(HttpSession httpSession) {
        Map<String, Object> attributes = new HashMap<>();
        Enumeration<String> names = httpSession.getAttributeNames();
        while (names.hasMoreElements()) {
            String name = names.nextElement();
            attributes.put(name, httpSession.getAttribute(name));
        }
        return new MySession(attributes);
    }

    public Object buildObject(HttpServletRequest request, Object obj) throws IllegalAccessException {
        Class<?> clazz = obj.getClass();
        Field[] attributes = clazz.getDeclaredFields();
        for (Field field : attributes) {
            String value = request.getParameter(field.getName());
            if (value == null || java.lang.reflect.Modifier.isStatic(field.getModifiers())
                    || field.isSynthetic()) {
                continue;
            }

            if (!checkType(field.getType())) {
                throw new IllegalArgumentException(
                        "Le champ '" + field.getName() + "' de " + clazz.getName()
                                + " n'est pas d'un type simple pris en charge");
            }

            field.setAccessible(true);
            field.set(obj, convertType(value, field.getType()));
        }
        return obj;
    }

    private FileDetail resolveFile(String parameterName, HttpServletRequest request) {
        String contentType = request.getContentType();
        if (contentType == null || !contentType.toLowerCase(Locale.ROOT).startsWith("multipart/")) {
            return null;
        }

        try {
            Part part = request.getPart(parameterName);
            if (part == null) {
                for (Part multipartPart : request.getParts()) {
                    if (multipartPart.getSubmittedFileName() != null
                            && !multipartPart.getSubmittedFileName().isBlank()) {
                        part = multipartPart;
                        break;
                    }
                }
            }
            return FileDetail.fromPart(part);
        } catch (IOException | ServletException | IllegalStateException e) {
            throw new IllegalArgumentException(
                    "Impossible de lire le fichier multipart '" + parameterName + "'", e);
        }
    }

    public Path saveUploadedFile(FileDetail file) throws IOException {
        if (file == null) {
            throw new IllegalArgumentException("Le fichier à sauvegarder est obligatoire");
        }

        String directory = null;
        try (java.io.InputStream propertiesStream = Utils.class.getClassLoader()
                .getResourceAsStream("application.properties")) {
            if (propertiesStream != null) {
                Properties properties = new Properties();
                properties.load(propertiesStream);
                directory = properties.getProperty("file.upload.directory");
            }
        }

        if (servletContext != null) {
            String configuredDirectory = servletContext.getInitParameter("file.upload.directory");
            if (configuredDirectory != null && !configuredDirectory.isBlank()) {
                directory = configuredDirectory;
            }
        }
        if (directory == null || directory.isBlank()) {
            directory = "uploads";
        }
        return file.save(Path.of(directory));
    }

    public void handleResult(Object result, UrlMethodMapping routeMapping,
            HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        if (routeMapping.getMethod().isAnnotationPresent(ApiRest.class)) {
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(JSON_MAPPER.writeValueAsString(result));
            return;
        }

        if (result instanceof String text && text.startsWith("redirect:/")) {
            response.sendRedirect(
                request.getContextPath() + text.substring("redirect:".length())
            );
            return;
        }
        if (result instanceof ModelAndView) {
            ModelAndView mv = (ModelAndView) result;
            String viewPath = resolveView(mv.getView());
            
            if (mv.getModel() != null) {
                for (Map.Entry<String, Object> entry : mv.getModel().entrySet()) {
                    request.setAttribute(entry.getKey(), entry.getValue());
                }
            }
            request.getRequestDispatcher(viewPath).forward(request, response);
            
        } else {
            String view = routeMapping.getMethod().getAnnotation(UrlMapping.class).view();
            if (!view.isBlank()) {
                request.setAttribute("result", result);
                request.getRequestDispatcher(resolveView(view)).forward(request, response);
                return;
            }
            if (result instanceof String) {
                try (PrintWriter out = response.getWriter()) {
                    out.println(result);
                }
                return;
            }
            throw new IllegalStateException(
                    "La route " + routeMapping.getMethod().getName()
                            + " doit définir une vue dans @UrlMapping(view = \"...\").");
        }
    }

    public void handleError(HttpServletResponse response, Exception e) throws IOException {
        System.err.println("[Framework Error] : " + e.getMessage());
        e.printStackTrace();  
        response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erreur interne du Framework : " + e.getMessage());
    }

    public void showDashboard(HttpServletRequest request, HttpServletResponse response, String requestURI , Map<UrlMethod, UrlMethodMapping> mapping) 
            throws IOException {
        try (PrintWriter out = response.getWriter()) {
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Framework Dashboard - Routes</title>");
            out.println("<style>");
            out.println("body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; margin: 40px; background-color: #f4f7f6; }");
            out.println("h1 { color: #333; border-bottom: 2px solid #333; padding-bottom: 10px; }");
            out.println("table { width: 100%; border-collapse: collapse; margin-top: 20px; background: white; box-shadow: 0 4px 6px rgba(0,0,0,0.1); }");
            out.println("th, td { padding: 12px 15px; text-align: left; border-bottom: 1px solid #ddd; }");
            out.println("th { background-color: #4CAF50; color: white; text-transform: uppercase; font-size: 14px; }");
            out.println("tr:hover { background-color: #f5f5f5; }");
            out.println(".method { font-weight: bold; padding: 4px 8px; border-radius: 4px; color: white; }");
            out.println(".get { background-color: #61afff; }");
            out.println(".post { background-color: #49cc90; }");
            out.println("</style>");
            out.println("</head>");
            out.println("<body>");
            
            out.println("<h1>🗺️ Liste des Routes Enregistrées</h1>");
            out.println("<p>URL actuelle appelée : <strong>" + requestURI + "</strong></p>");

            if (mapping == null || mapping.isEmpty()) {
                out.println("<p style='color: red;'>⚠️ Aucune route n'a été détectée dans l'application.</p>");
            } else {
                out.println("<table>");
                out.println("<thead>");
                out.println("<tr>");
                out.println("<th>URL</th>");
                out.println("<th>Méthode HTTP</th>");
                out.println("<th>Classe Contrôleur</th>");
                out.println("<th>Méthode Java</th>");
                out.println("</tr>");
                out.println("</thead>");
                out.println("<tbody>");

                for (Map.Entry<UrlMethod, UrlMethodMapping> entry : mapping.entrySet()) {
                    UrlMethod urlKey = entry.getKey();
                    UrlMethodMapping mappingVal = entry.getValue();
                    String methodClass = urlKey.getMethod().toLowerCase();

                    out.println("<tr>");
                    out.println("<td><code>" + urlKey.getUrl() + "</code></td>");
                    out.println("<td><span class='method " + methodClass + "'>" + urlKey.getMethod() + "</span></td>");
                    out.println("<td>" + mappingVal.getControllerClass().getName() + "</td>");
                    out.println("<td><code>" + mappingVal.getMethod().getName() + "()</code></td>");
                  out.println("</tr>");
                }
                out.println("</tbody>");
                out.println("</table>");
              }
            out.println("</body>");
            out.println("</html>");
        }
    }

} 
