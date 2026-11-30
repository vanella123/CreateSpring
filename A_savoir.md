- ## Front controller : 
- Point d'entree de tous les url , elle va intercepter l'url et decide de quel controller il doit utiliser et 
c'est la methode ProcessRequest qui le fait 
## Annotation :metadonne , etiquette pour donner des instructions 
- @Target : ou a ton le droit de coller cette etiquette 
- @Retention : jusqu'a quand elle tourne cette annotation 
- Comment marche le getMapping { String value } : 
        - interception de l'url dans le servlet
        - il va trouver le controller 
        - il va regarder les methodes de ce controller 
        - voit le GetMapping -> value () correspond au url intercepter , value sert de routage 

        ## Upload de fichiers

        Un formulaire qui envoie un fichier doit utiliser `method="post"` et
        `enctype="multipart/form-data"`. Une méthode de contrôleur peut recevoir un
        paramètre `utils.FileDetail` dont le nom correspond à l'attribut `name` du
        champ `<input type="file">` :

        ```java
        @UrlMapping(url = "/employe/save", method = "POST")
        public String save(FileDetail rectoCIN, HttpServletRequest request) throws IOException {
            Path fichier = new Utils(request.getServletContext()).saveUploadedFile(rectoCIN);
            return fichier.toString();
        }
        ```

        `FileDetail` contient le nom original (`getNameFile()`), l'extension
        (`getExtension()`) et le contenu (`getBytes()`). La sauvegarde utilise le
        répertoire configuré par `file.upload.directory`; le nom du fichier est
        nettoyé avant l'écriture pour empêcher une sortie du dossier de destination.

## Protection d'une route par authentification

L'annotation `@Auth` protège une méthode annotée avec `@UrlMapping`. Le framework
vérifie que la session HTTP existe et contient une valeur non nulle pour la clé
configurée dans le paramètre d'initialisation `auth.session.attribute`. Une valeur
booléenne `false` ou une chaîne vide ne valide pas l'authentification. En l'absence
de session authentifiée, la route répond avec le statut HTTP 401 sans appeler le
contrôleur.

Déclarez le nom de la clé de session sur le servlet frontal dans le `web.xml` de
l'application :

```xml
<servlet>
    <servlet-name>servlet.FrontControllerServlet</servlet-name>
    <servlet-class>servlet.FrontControllerServlet</servlet-class>
    <init-param>
        <param-name>auth.session.attribute</param-name>
        <param-value>utilisateurConnecte</param-value>
    </init-param>
</servlet>
<servlet-mapping>
    <servlet-name>servlet.FrontControllerServlet</servlet-name>
    <url-pattern>/</url-pattern>
</servlet-mapping>
```

Le code de connexion de l'application doit enregistrer l'utilisateur sous cette
clé, par exemple `request.getSession().setAttribute("utilisateurConnecte", utilisateur)`.
Une route protégée s'écrit ainsi :

```java
@Auth
@UrlMapping(url = "/notes", method = "GET")
public String afficherNotes() {
    return "Notes de l'étudiant";
}
```

## Cycle de vie des contrôleurs

Le framework conserve une seule instance de chaque classe de contrôleur pour toute
la durée de vie de son `Utils` (créé une fois par le `FrontControllerServlet`).
Toutes les routes d'une même classe utilisent donc cette instance, même si elles
pointent vers des méthodes différentes. Les contrôleurs étant partagés entre les
requêtes, leurs champs ne doivent pas contenir de données propres à une requête;
utilisez les paramètres de méthode, la requête ou la session pour ces données.
  