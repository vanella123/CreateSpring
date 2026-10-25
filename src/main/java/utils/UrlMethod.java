package utils;

import java.util.*;
public class UrlMethod {
    private String url;
    private String method;
    public UrlMethod(String url , String method) {
        this.url = url;
        this.method = method;
    }
    public String getUrl() {
        return url; 
    }
    public String getMethod() {
        return method; 
    }
    public UrlMethod(){}
   @Override
    public boolean equals(Object obj) {
        // 1. Si c'est exactement le même objet en mémoire, ils sont égaux
        if (this == obj) {
            return true;
        }
        
        // 2. Si l'objet est nul ou n'est pas de la classe UrlMethod, ils ne sont pas égaux
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        
        // 3. On convertit l'objet en UrlMethod pour comparer les attributs
        UrlMethod other = (UrlMethod) obj;
        
        // 4. Comparaison de l'URL et de la méthode HTTP
        return this.url.equals(other.url) && this.method.equals(other.method);
    }

    @Override
    public int hashCode() {
        return Objects.hash(url, method);
    }
    
    public boolean checkUrl(String url){
        String [] urls = url.split("?") ;
        if(urls.length == 0 ){
            return false ; 
        }
        return true ;  
    } 

    public Map<String , Object> getParameter(String url){
        String [] urls = url.split("?") ;
        Map<String , Object> urlParameter = new HashMap<>() ; 
        String [] urlsParametre = urls[1].split("&") ;
        for(String uP : urlsParametre){
            String [] element = uP.split("=") ; 
            urlParameter.put(element[0] , element[1]) ; 
        }
        return  urlParameter ; 
    }
} 
// localhost:8080//apppp/test?id=09&
