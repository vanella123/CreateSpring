## =================== 09/06/26 ========================================
- architecture dossier [ok]
- creation de repository [ok]
- mettre le projet sur github [ok]
## But : terena mandalo amnio servlet io daoly ny url rehetra 
- apprendre le pull request : elle permet a ce que les autres dev puissent donner leur avis sur la modification faites par les autres users [ok]
- apprendre c'est quoi process request , print out (url) [ok]
- 
#### Comment : - on met dans xml : mapping le lien du framework , ce que le deploy.sh doit sortir c'est un fichier .jar , urlParam 
- creer une application web pour tester que le framework marche 

## ================= 15/06/26 ================================
Class : controller 
@controller 
lister (RequestMapping ) : annoter getMapping {
    model vue 
} 
le class zany fatany le spring oe controller 
ainy manao banding automatique : parametre avy any anaty requete 
annotation : - methode , classe , attribut , 
aiza no mipetraka , cree classe ray aiza no asina anio annotation io 
Ao anaty application de test afaka micree controller de anotena am controller atsika 
Mianatra manao anle annotation , aona raha icree anotation 
tenenina le annotation oe aiza avy no azo anapina anazy , inona daoly variable azo apetraka ao anatinle anotation , atao ao anaty application de test 
Micreer classe ray anotena amle classe avy creena , 
## ================= 16/06/26 ================================= SPRINT 1 
- cree classe anotation : cree classe controller framework [ok]
- test : creer classe controller [ok] 
- but : fatatrle framewrok oe reto avy le controller [ok]
- bout de code : mandro anle code rehetra anaaty class excuter lors du demmarage ny anle app executer soit premier appel anle frontservlet ( implementation listenr : au demmarage de executer le code ) [init] 
- Code : - mila fantatra daoly le controller rehetra 
      - FrontServlet : List<String> listeController : init anle classe rehetra ao anaty path , de jerena pour chaque classe ao anaty classe path jerena oe misy anle annotation controller ve ito de ajoutena anaty liste 
      - proceess request : boucler lister de affichena 
      - tsara indrindra : omena le pakcgae anle controller (par configuration ) mamaky anle classe web.xml , de jerena oe iza avy no manao annotation anty test , web.xml : manisy variable , valeur le package misy anle controller anle app test
      - class utilitaire : methode : misy ve ty annotation ty sa tsisy , omeo le package , mitady anle classe retraretra 
      - micree classe listener declarena ao anaty .xml anle client , mimplimente listener 
## ==================== 19/06/26 ==============================   SPRINT 2 
tanjona anana url : iza controller sy methode associer amniny controller iny 
annotation azo apetraka am methode @urlMapping : mila variable io annotation io 
- Partie test  : Class EmpController , [
          - @UrlMapping("/emp/list")
          - Liste 
          - rehefa hita oe ty annoter controller de aveo jerena daoly ny methode ny de jerena raha misy anotation anle am url ve leizy 
          - /emp/new : le controller -> ty le methode 
          - aiko le url sa tsy aiko rehefa tsy ay de mi trhows , de affichena oe tsy fantatro io fa reto iany ny fantatro 
- ] 
## ==================== 23/06/26 =========================== APPROCHE : SPRINT 2 
- apres revu de code : -> 
- manaz 
## sprint 3  : 
- TestController : url /test 
- micree classe ray vaova o de :  
  ## sprint 3 bis : 
## ==================== 30/06/26 ========================== sprint 3 
- ajouter : fonction nom du methode (get na post ) dans urlMapping 
- creer une classe UrlMappingMethod : methode (le fonction ) , class misy anazy 
- UrlMethod : attribut url et method (predefinir la fonction equals )
- Controller: Map<UrlMethod, UrlMappingMethod>



## sprint 4 : 
- tsy tokony initialiser mintsy le code 
- listener :         <param-value>controller</param-value>
on deplace les codes dans init dans un listener , on cree un listener , si le listener leve une exception alors l'application n'est meme pas demarrer , et on aura une erreur dans log 
- init minitisaliser anle map 
- stuck et hip 
## ============================ 14/07/26 ============================
## SPRINT 5 : 
## ============================= model and view =================
- manao fonction miliste zavatra 
- ModelAndView 
 
## sprint 8 
input type file 
rehefa tong any anaty serveur de misy type hoe file ve ? 
misy fichier misy file tonga ao 
manao formulaire de le actions any le formumaire zany makany 
formulaire ajout methode save 
mitontona ao am save de manana instance de atreo loaa

raha aclass MapFilemny champ anah formulaire misy type file 
mila tonga ao anaty champ
stockena any anaty serveur ve sa base de donnée 
aona ny atongavany ao am type d'actions any zany 

mandray parametre 

manamboatra objet (okey)
traitement anah file 
ao anaty objet employe mandray CIN type byte => de bindena 
manana class employe model employe nom , .... 
employe scan cin ohatra  => type tableau byte
asiana map no mety ao anaty objet 

micreer class de le classe tsika no atao type any  => mapfile attribut filename ,...  de le tableau anah byte 
raha misy type rectoCIN misy amny parametre de micreer instance anah mapfile de azo alohany request de alaiko ny anarany aveo

- creation d'une classe : nom du fichier , extensions , byte[]

sauvegarder anaty fichier le byte 
servlet de porduction 
atao anaty properties le nom anle fichier apina anleizy fa tsy atao en dur 

## Sprint 9 : session 
ataovy izay ahatonga any le session any le utilisateur disponible ao anaty controlleur any le developpeur
controlleur dev : 
comportement servlet , instance ray indrayy iany de in no mamaly requette retraretra , ao anaty contexte 
clé anarany le controlleur de valeur le instance 
de mijery hoe misy na tsia 
manisy attribut ao anaty controlleur 
parametre methode d'actions foana  
manaboatra class session atsika mahita aniny le parametre atsika de injectena 
raha ohatra ve isakiny methode d'actions izay mila session , de icree anio class io foana ve izy ? problem anah mémoire (il faut éviter)
class methode standard , afaka mi suppr ao anaty variable d'actions 
Map session 
pour chaque session ray iany , 
creer class ray mysession de misy map,string, objet , asiana methode utilitaire (micrecuperer variable )
type vaovao creen tsiak in apetraka aoa anaty methode d'actions 
de afaka milalao supp,retraretra 
cote framework : traintement paramettre , type session antsiak de micree instance => map ao anatiny fenoina a partir httppSession , boucle de apetraka ao
vita ny invoke de mila atao à jour le httpsession 
tazonmina ny anarany le variable nasina any le Map de in aveo no tsindrina amny in le httpsession rhf vita le invoke any le session 
tsindrina => bouclena fotsiny loa,tanjona mba tsy misy httppSession direct be any amny le développeur ,
le session loa no atao fa mbola tsy atao le instance loa 
de jerena ny coté performance am larobia

## sprint 10 : 
method d'action , controller developpeur associena am url , misy amle methode reny tsy maintsy connecte vo afaka miexecuter azy 
ty role etudiant vo afaka miexecuter anty 
manao anotation vaovao 
    auth : methode de verification 
    raha misy aniny de jereny any anaty session 
    inona ny anaranle variable fa authentifier le olona sa tsia : par convention (non) , anatina web.xml rehefa hidefinir anle frontservlet 
    de ao manisy init-param : ty nenarany variable necessaire ijerena oe connecte le olona sa tsia 
    mandray note 

## sprint 11 : 
Pour cet Sprint-11 
avant : dans notre app de test, on avait par exemple une classe EtudiantControl'er.java contenant des méthodes dedans et quand on entre dans cette classe, notre framework créé à chaque fois une instance de cet controller quand on l'appelle, par exemple on utilise méthode1 , méthode2 ....
Objectif : rendre notre framework pour que lorsqu'il appelle un controller dans ce FrontControllerServlet , il instance UNE FOIS Seulement un contrôler et n'instance plus quand il appelle plus tard ce controller