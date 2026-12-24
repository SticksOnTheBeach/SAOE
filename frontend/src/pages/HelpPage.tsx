import { useState } from "react"

function HelpPage() {
  const [tutoSelected, setTutoSelected] = useState<number | null>(0)
  
  return (
    <div>
      <h1 className='text-4xl text-center pt-5 pb-10 text-[#4D4D4D]'>Tutoriels</h1>
      <div className="flex flex-col mx-[20%]"> 
        <div className="flex space-between bg-gray-200 border-1 border-gray-500">
          <h2 onClick={() => setTutoSelected(1)} className={`flex-1 text-center border-1 border-gray-500 py-3 cursor-pointer ${tutoSelected == 1 ? 'bg-gray-200 font-bold' : 'bg-gray-300 hover:bg-gray-200'}`}>Promotions</h2>
          <h2 onClick={() => setTutoSelected(2)} className={`flex-1 text-center border-1 border-gray-500 py-3 cursor-pointer ${tutoSelected == 2 ? 'bg-gray-200 font-bold' : 'bg-gray-300 hover:bg-gray-200'}`}>Salles</h2>
          <h2 onClick={() => setTutoSelected(3)} className={`flex-1 text-center border-1 border-gray-500 py-3 cursor-pointer ${tutoSelected == 3 ? 'bg-gray-200 font-bold' : 'bg-gray-300 hover:bg-gray-200'}`}>Controles</h2>
          <h2 onClick={() => setTutoSelected(4)} className={`flex-1 text-center border-1 border-gray-500 py-3 cursor-pointer ${tutoSelected == 4 ? 'bg-gray-200 font-bold' : 'bg-gray-300 hover:bg-gray-200'}`}>Profil</h2>
        </div>
        <div className="bg-gray-200">
          <div className={`${tutoSelected == 0 ? '' : 'hidden'}`}>
            <p className="text-center text-2xl my-50">Choisissez une catégorie</p>
          </div>
          <div className={`${tutoSelected == 1 ? '' : 'hidden'}`}>
            <img src="/tuto/header_promo.png" alt="" />
            <h3 className="text-center my-5 text-xl">Gestion et creation des promotions</h3>
            <div className="flex flex-col gap-3 px-5 pb-8">
              <p>
                Dans cette page, il est possible de créer une promotion ou d'en modifier une déjà existante. Une promotion regroupe des élèves,
                répartis en groupes, qui pourront ensuite être placés dans une salle lors d'un contrôle.
              </p>
              <p>
                Chaque promotion apparaît dans l'onglet « Mes Promos » sous forme de case, avec son nom et son nombre d'étudiants.
              </p>

              <h4 className="pt-5 text-lg font-bold">Étape 1 : Créer la promotion</h4>
              <p>
                Dans l'onglet « Mes Promos », cliquez sur la case « + » pour ouvrir l'outil de création de la promotion. Saisissez son nom dans
                le champ en haut de la fenêtre, par exemple « BUT 2 ».
              </p>

              <h4 className="pt-5 text-lg font-bold">Étape 2 : Les groupes</h4>
              <p>Les élèves d'une promotion sont rangés par groupes (TD, TP…). Dans la partie « Groupes » :</p>
              <ul className="list-disc pl-10">
                <li>Cliquez sur « + Ajouter un groupe + », saisissez son nom, puis validez avec la coche verte ou annulez avec la croix.</li>
                <li>
                  Pour supprimer un groupe, cliquez sur la corbeille à côté de son nom. <span className="font-bold">Attention :</span> tous les
                  élèves de ce groupe sont supprimés avec lui.
                </li>
              </ul>

              <h4 className="pt-5 text-lg font-bold">Étape 3 : Les élèves</h4>
              <p>La partie « Eleves » affiche un tableau par groupe. Pour chaque élève, renseignez :</p>
              <ul className="list-disc pl-10">
                <li><span className="font-bold">Prénom et Nom</span> : obligatoires pour chaque ligne.</li>
                <li><span className="font-bold">Groupe</span> : le groupe de l'élève, à choisir dans la liste. Il permet aussi de changer un élève de groupe.</li>
                <li>
                  <span className="font-bold">Aménagements</span> : à cocher si l'élève en a besoin : prise électrique, accès PMR ou tiers-temps.
                  Ils seront pris en compte lors du placement.
                </li>
              </ul>
              <p>
                Le bouton « + » en bas de chaque tableau ajoute une ligne vide pour un nouvel élève. La corbeille au bout d'une ligne supprime
                l'élève, après confirmation. Une ligne vide ajoutée par erreur doit être supprimée avant d'enregistrer.
              </p>

              <h4 className="pt-5 text-lg font-bold">Importer les élèves depuis un fichier CSV</h4>
              <p>
                Plutôt que de saisir les élèves un par un, il est possible d'importer un fichier CSV avec le bouton « Importer un CSV ».
                Le fichier doit avoir une ligne d'en-tête, puis un élève par ligne, avec les colonnes séparées par des points-virgules :
              </p>
              <p className="rounded-md bg-gray-100 px-4 py-2 font-mono text-sm">
                Prénom;Nom;Groupe;Promotion;Particularité 1;Particularité 2…
                <br />Léa;Martin;G4A;BUT2;Tiers temps
                <br />Jean;Dupont;G4B;BUT2;
              </p>
              <p>Les colonnes de particularités sont facultatives : il peut y en avoir autant que nécessaire, ou aucune.</p>

              <h4 className="pt-5 text-lg font-bold">Étape 4 : L'enregistrement</h4>
              <p>
                Une fois la promotion complète, cliquez sur « Enregistrer la promotion ». Un message « Promotion enregistrée. » confirme
                l'enregistrement, et la promotion apparaît dans « Mes Promos ».
              </p>

              <h4 className="pt-5 text-lg font-bold">Modifier ou supprimer une promotion</h4>
              <p>En survolant une promotion dans « Mes Promos », des boutons apparaissent :</p>
              <ul className="list-disc pl-10">
                <li><span className="font-bold">Le crayon</span> : rouvre la promotion pour modifier son nom, ses groupes ou ses élèves.</li>
                <li>
                  <span className="font-bold">La corbeille</span> : supprime la promotion après confirmation, ainsi que tous ses élèves. Cette
                  action est définitive.
                </li>
              </ul>
            </div>
          </div>
          <div className={`${tutoSelected == 2 ? '' : 'hidden'}`}>
            <img src="/tuto/header_classroom.png" alt="" />
            <h3 className="text-center my-5 text-xl">Gestion et creation des salles</h3>
            <div className="flex flex-col gap-3 px-5 pb-8">
              <p>Comme pour les promotions, il est possible de créer ou de modifier une salle.</p>
              <p>
                Une salle est définie par un nom, son nombre de colonnes et son nombre de lignes. Le quadrillage obtenu représente les emplacements,
                qui pourront être une place disponible, une place interdite ou un couloir. Si la place est disponible, il est possible d'y ajouter
                des priorités en fonction d'aménagements ou de handicaps.
              </p>
              <p>
                Dans les deux cas, l'action se fait sur deux interfaces. La première permet de définir les paramètres de la salle (le nom, le nombre
                de lignes et de colonnes). La deuxième permet de paramétrer chaque emplacement de la salle.
              </p>

              <h4 className="pt-5 text-lg font-bold">Étape 1 : Les caractéristiques de la salle</h4>
              <p>Dans l'onglet « Mes Salles », cliquez sur la case « + » pour ouvrir l'outil de création de salle.</p>
              <img src="/tuto/tuto_salles2.png" alt="La case « + » de la page Mes Salles, entourée" className="rounded-md border-1 border-gray-400" />
              <p>Renseignez ensuite :</p>
              <ul className="list-disc pl-10">
                <li><span className="font-bold">Nom de la classe</span> : le nom de la salle, par exemple « R46-47 ».</li>
                <li><span className="font-bold">Nombre de colonnes</span> : le nombre d'emplacements par rangée (100 au maximum).</li>
                <li><span className="font-bold">Nombre de lignes</span> : le nombre de rangées (100 au maximum).</li>
              </ul>
              <p>
                Un aperçu du plan de classe s'affiche à droite avec le nombre de places total. Cliquez sur « Continuer » pour passer à la
                configuration des emplacements.
              </p>

              <h4 className="pt-5 text-lg font-bold">Étape 2 : La configuration des emplacements</h4>
              <p>
                La salle s'affiche sous forme de grille. Le haut de la grille correspond au bureau de l'enseignant. Chaque carré représente un
                emplacement, qui peut être :
              </p>
              <ul className="list-disc pl-10">
                <li><span className="font-bold">Une place disponible</span> : une place qui sera attribuée à un élève sans condition particulière.</li>
                <li><span className="font-bold">Une place interdite</span> : une place qui ne sera attribuée à aucun élève.</li>
                <li><span className="font-bold">Un couloir</span> : un passage, qui ne peut donc pas être attribué à un élève.</li>
              </ul>
              <p>Une place disponible peut en plus recevoir un ou plusieurs aménagements :</p>
              <ul className="list-disc pl-10">
                <li><span className="font-bold">Accès PMR</span> : une place prioritaire pour les personnes à mobilité réduite.</li>
                <li><span className="font-bold">Prise électrique</span> : une place prioritaire pour les élèves qui ont besoin d'une prise (ordinateur, appareil médical…).</li>
              </ul>
              <p>Deux modes de sélection sont disponibles grâce à l'interrupteur « Simple / Multiple » en haut à gauche :</p>
              <ul className="list-disc pl-10">
                <li>
                  <span className="font-bold">Simple</span> : cliquez sur un emplacement, un menu s'ouvre et vous choisissez son statut. Pour ajouter un
                  aménagement, cliquez sur « Aménagement(s) » puis choisissez-le dans la deuxième fenêtre. « Retour » ramène au menu précédent.
                </li>
                <li>
                  <span className="font-bold">Multiple</span> : cliquez sur plusieurs emplacements pour les sélectionner (ils s'entourent de bleu), ou
                  cliquez sur le numéro d'une ligne ou la lettre d'une colonne pour la sélectionner en entier. Choisissez ensuite dans le menu déroulant
                  le statut ou l'aménagement à appliquer à toute la sélection.
                </li>
              </ul>
              <p>À tout moment, le lien « Help » en haut à gauche de la page rappelle ces explications.</p>

              <h4 className="pt-5 text-lg font-bold">Étape 3 : L'enregistrement</h4>
              <p>
                Une fois le plan terminé, cliquez sur « Sauvegarder » en bas du panneau de gauche. La salle apparaît alors dans l'onglet « Mes Salles »
                avec son nombre de places disponibles.
              </p>

              <h4 className="pt-5 text-lg font-bold">Modifier, dupliquer ou supprimer une salle</h4>
              <p>En survolant une salle dans « Mes Salles », trois boutons apparaissent :</p>
              <ul className="list-disc pl-10">
                <li><span className="font-bold">Le crayon</span> : modifie la salle, en repassant par les deux mêmes étapes.</li>
                <li><span className="font-bold">La copie</span> : crée une copie de la salle, nommée « (copie) », pratique pour des salles identiques.</li>
                <li><span className="font-bold">La corbeille</span> : supprime la salle après confirmation. Cette action est définitive.</li>
              </ul>
            </div>
          </div>
          <div className={`${tutoSelected == 3 ? '' : 'hidden'}`}>
            <img src="/tuto/header_control.png" alt="" />
            <h3 className="text-center my-5 text-xl">Gestion et creation des plans</h3>
            <div className="flex flex-col gap-3 px-5 pb-8">
              <p>
                L'onglet « Contrôle » permet de générer le plan de placement des élèves pour une évaluation, et de retrouver les plans déjà créés.
                Avant de générer un plan, il faut avoir créé au moins une salle et une promotion (voir les tutoriels « Salles » et « Promotions »).
              </p>
              <p>
                Le plan est calculé automatiquement : chaque élève reçoit une place disponible, en tenant compte des aménagements des élèves
                (accès PMR, prise électrique…) et de ceux des places de la salle.
              </p>

              <h4 className="pt-5 text-lg font-bold">Étape 1 : Lancer la création d'un plan</h4>
              <p>Dans l'onglet « Contrôle », cliquez sur le bouton « Générer un placement » en haut de la page.</p>

              <h4 className="pt-5 text-lg font-bold">Étape 2 : Les paramètres du placement</h4>
              <p>Dans le panneau « Paramètres de placements » à gauche, renseignez :</p>
              <ul className="list-disc pl-10">
                <li><span className="font-bold">Nom du placement</span> : le nom du plan, par exemple « R50/BUT2 ».</li>
                <li><span className="font-bold">Salle</span> : la ou les salles où se déroule le contrôle.</li>
                <li><span className="font-bold">Promotion</span> : la ou les promotions qui passent le contrôle.</li>
              </ul>
              <p>
                Plusieurs salles ou plusieurs promotions peuvent être cochées dans les menus déroulants, par exemple pour répartir une promotion
                nombreuse dans deux salles.
              </p>

              <h4 className="pt-5 text-lg font-bold">Étape 3 : Les conditions de placement</h4>
              <p>
                Sous les paramètres, des cases à cocher ajoutent des règles au placement. Par exemple, « Séparer les élèves d'un même groupe »
                évite que deux élèves du même groupe soient assis côte à côte.
              </p>

              <h4 className="pt-5 text-lg font-bold">Retrouver un plan : l'historique</h4>
              <p>
                Sous le bouton « Générer un placement », la partie « Historique des placements » liste les plans déjà créés. Cliquez sur un plan
                pour afficher sa fiche :
              </p>
              <ul className="list-disc pl-10">
                <li>la salle et la promotion utilisées ;</li>
                <li>les dates de création et de dernière modification ;</li>
                <li>le nom de la personne qui l'a créé ;</li>
                <li>un aperçu de la salle.</li>
              </ul>
              <p>Le bouton « Charger le plan » ouvre le plan complet pour le consulter.</p>
            </div>
          </div>
          <div className={`${tutoSelected == 4 ? '' : 'hidden'}`}>
            <img src="/tuto/header_profile.png" alt="" />
            <h3 className="text-center my-5 text-xl">Gestion du profil</h3>
            <div className="flex flex-col gap-3 px-5 pb-8">
              <p>
                La page de profil regroupe vos informations personnelles et les paramètres de l'application. Pour y accéder, cliquez sur votre
                photo de profil en haut à droite, puis sur « Mon Profil » dans le menu qui s'ouvre.
              </p>
              <p>
                Ce même menu donne aussi accès au « Tutoriel », c'est-à-dire cette page, et au bouton « Déconnexion » pour quitter votre session.
              </p>

              <h4 className="pt-5 text-lg font-bold">Vos informations</h4>
              <p>En haut de la page s'affichent votre photo, votre nom et votre identifiant. L'encadré « Informations » contient ensuite :</p>
              <ul className="list-disc pl-10">
                <li><span className="font-bold">Prénom et Nom</span> : modifiables directement dans leur champ.</li>
                <li><span className="font-bold">Statut éducatif</span> : votre rôle dans l'établissement. Il n'est pas modifiable.</li>
                <li><span className="font-bold">Email et Téléphone</span> : modifiables avec le bouton « Modifier » placé à côté.</li>
                <li><span className="font-bold">Mot de passe</span> : modifiable avec le bouton « Modifier mon mot de passe ».</li>
              </ul>

              <h4 className="pt-5 text-lg font-bold">Les paramètres</h4>
              <p>L'encadré « Paramètres » permet de personnaliser l'application :</p>
              <ul className="list-disc pl-10">
                <li><span className="font-bold">Thème</span> : l'apparence de l'application, claire, sombre, ou identique à celle de votre système.</li>
                <li><span className="font-bold">Langage</span> : la langue de l'interface.</li>
                <li>
                  <span className="font-bold">Footer interactif</span> : l'interrupteur « Off / On » affiche ou masque le pied de page qui présente
                  l'équipe de développement.
                </li>
                <li><span className="font-bold">Contribuez à nos études</span> : le lien « Faire un don » permet de soutenir l'équipe du projet.</li>
              </ul>

              <h4 className="pt-5 text-lg font-bold">Vos données et votre compte</h4>
              <p>Toujours dans les paramètres, deux boutons permettent de gérer vos données :</p>
              <ul className="list-disc pl-10">
                <li><span className="font-bold">Supprimer mes données</span> : efface les données associées à votre compte.</li>
                <li><span className="font-bold">Supprimer mon compte</span> : supprime définitivement votre compte.</li>
              </ul>

              <h4 className="pt-5 text-lg font-bold">L'enregistrement</h4>
              <p>
                Une fois vos changements faits, cliquez sur « Sauvegarder les modifications » en bas de la page pour les enregistrer.
              </p>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}
export default HelpPage
