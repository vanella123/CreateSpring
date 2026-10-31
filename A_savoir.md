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
  