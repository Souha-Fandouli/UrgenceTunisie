package com.example.urgencetunis.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ExpandableListView;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import com.example.urgencetunis.databinding.FragmentFirstAidBinding;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class FirstAidFragment extends Fragment {

    private FragmentFirstAidBinding binding;
    private HashMap<String, List<String>> firstAidData;
    private List<String> firstAidTitles;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentFirstAidBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupFirstAidData();
        setupExpandableListView();
    }

    private void setupFirstAidData() {
        firstAidData = new HashMap<>();
        firstAidTitles = new ArrayList<>();

        // Arrêt cardiaque
        List<String> cardiacArrest = new ArrayList<>();
        cardiacArrest.add("1. Vérifiez la sécurité de la scène et portez des gants si disponibles");
        cardiacArrest.add("2. Vérifiez la conscience de la personne : tapotez et criez \"Ça va ?\"");
        cardiacArrest.add("3. Appelez immédiatement les secours : 190 (SAMU) ou 198 (Protection Civile)");
        cardiacArrest.add("4. Vérifiez la respiration : regardez si la poitrine se soulève");
        cardiacArrest.add("5. Commencez la RCP : 30 compressions thoraciques suivies de 2 insufflations");
        cardiacArrest.add("6. Positionnez les mains au milieu de la poitrine, bras tendus");
        cardiacArrest.add("7. Effectuez 100-120 compressions par minute");
        cardiacArrest.add("8. Utilisez un DAE (Défibrillateur Automatique Externe) si disponible");
        cardiacArrest.add("9. Continuez jusqu'à l'arrivée des secours ou reprise de la respiration");
        firstAidData.put("🫀 Arrêt Cardiaque - RCP", cardiacArrest);
        firstAidTitles.add("🫀 Arrêt Cardiaque - RCP");

        // Étouffement adulte
        List<String> chokingAdult = new ArrayList<>();
        chokingAdult.add("1. Demandez \"Vous étouffez ?\" - si la personne ne peut pas parler, agissez");
        chokingAdult.add("2. Donnez 5 tapes fermes dans le dos entre les omoplates");
        chokingAdult.add("3. Si inefficace, effectuez 5 compressions abdominales (Manœuvre de Heimlich)");
        chokingAdult.add("4. Placez-vous derrière la personne, poings au-dessus du nombril");
        chokingAdult.add("5. Effectuez des pressions vers l'intérieur et vers le haut");
        chokingAdult.add("6. Alternez tapes dans le dos et compressions abdominales");
        chokingAdult.add("7. Si la personne devient inconsciente, commencez la RCP");
        chokingAdult.add("8. Appelez les secours (190) si l'objet n'est pas expulsé rapidement");
        firstAidData.put("😮 Étouffement (Adulte/Enfant+)", chokingAdult);
        firstAidTitles.add("😮 Étouffement (Adulte/Enfant+)");

        // Étouffement nourrisson
        List<String> chokingBaby = new ArrayList<>();
        chokingBaby.add("1. Placez le bébé à plat ventre sur votre avant-bras, tête plus basse que le corps");
        chokingBaby.add("2. Donnez 5 tapes fermes entre les omoplates avec le talon de la main");
        chokingBaby.add("3. Retournez le bébé sur le dos, tête toujours plus basse");
        chokingBaby.add("4. Effectuez 5 compressions thoraciques avec 2 doigts");
        chokingBaby.add("5. Vérifiez la bouche et retirez délicatement tout objet visible");
        chokingBaby.add("6. Alternez tapes dans le dos et compressions thoraciques");
        chokingBaby.add("7. Si le bébé devient inconscient, commencez la RCP pédiatrique");
        chokingBaby.add("8. Appelez immédiatement les secours (190)");
        firstAidData.put("👶 Étouffement (Nourrisson <1 an)", chokingBaby);
        firstAidTitles.add("👶 Étouffement (Nourrisson <1 an)");

        // Saignement grave
        List<String> bleeding = new ArrayList<>();
        bleeding.add("1. Appliquez une pression directe sur la blessure avec un pansement stérile");
        bleeding.add("2. Si possible, portez des gants de protection");
        bleeding.add("3. Surélevez le membre blessé au-dessus du niveau du cœur");
        bleeding.add("4. Maintenez la pression pendant au moins 10-15 minutes");
        bleeding.add("5. Ne retirez pas le premier pansement s'il est imbibé - ajoutez-en un autre");
        bleeding.add("6. Si le saignement traverse les pansements, appuyez plus fort");
        bleeding.add("7. Allongez la personne et surélevez les jambes si elle est pâle ou choquée");
        bleeding.add("8. Appelez les secours (190) si : saignement abondant, pâleur, confusion");
        firstAidData.put("🩸 Saignement Grave", bleeding);
        firstAidTitles.add("🩸 Saignement Grave");

        // Brûlure
        List<String> burn = new ArrayList<>();
        burn.add("1. Refroidissez immédiatement à l'eau courante tiède 10-20 minutes");
        burn.add("2. Retirez délicatement vêtements et bijoux (sauf s'ils collent à la peau)");
        burn.add("3. Ne percez pas les cloques - elles protègent des infections");
        burn.add("4. Ne mettez pas de glace, beurre, huile ou autres remèdes maison");
        burn.add("5. Couvrez avec un pansement stérile non adhérent ou un linge propre");
        burn.add("6. Donnez de l'eau à boire si la brûlure est étendue");
        burn.add("7. Consultez immédiatement pour : brûlures étendues, sur le visage, mains, articulations");
        burn.add("8. Appelez les secours (190) pour les brûlures chimiques ou électriques");
        firstAidData.put("🔥 Brûlure", burn);
        firstAidTitles.add("🔥 Brûlure");

        // Fracture
        List<String> fracture = new ArrayList<>();
        fracture.add("1. Immobilisez la zone blessée dans la position où vous l'avez trouvée");
        fracture.add("2. Ne tentez pas de redresser ou remettre en place");
        fracture.add("3. Appliquez de la glace (entourée d'un tissu) pour réduire l'enflure");
        fracture.add("4. Surélevez le membre si possible sans causer de douleur");
        fracture.add("5. Utilisez des attelles improvisées (planche, journal roulé, couverture)");
        fracture.add("6. Vérifiez la circulation sous la blessure (couleur, chaleur, sensation)");
        fracture.add("7. Donnez des antidouleurs si disponibles et sans contre-indication");
        fracture.add("8. Transportez aux urgences ou appelez les secours (190) selon la gravité");
        firstAidData.put("🦴 Fracture & Trauma", fracture);
        firstAidTitles.add("🦴 Fracture & Trauma");

        // Perte de conscience
        List<String> unconscious = new ArrayList<>();
        unconscious.add("1. Vérifiez la sécurité de la scène avant d'approcher");
        unconscious.add("2. Vérifiez la conscience : tapotez et criez \"Ça va ?\"");
        unconscious.add("3. Appelez immédiatement les secours (190)");
        unconscious.add("4. Vérifiez la respiration : regardez, écoutez, sentez pendant 10 secondes");
        unconscious.add("5. Si la personne respire : placez en Position Latérale de Sécurité (PLS)");
        unconscious.add("6. PLS : pliez un genou, roulez vers vous, maintenez la tête");
        unconscious.add("7. Couvrez la personne pour prévenir l'hypothermie");
        unconscious.add("8. Surveillez la respiration en attendant les secours");
        unconscious.add("9. Si absence de respiration : commencez la RCP immédiatement");
        firstAidData.put("😴 Perte de Conscience", unconscious);
        firstAidTitles.add("😴 Perte de Conscience");

        // Coup de chaleur
        List<String> heatStroke = new ArrayList<>();
        heatStroke.add("1. Déplacez la personne dans un endroit frais et ombragé");
        heatStroke.add("2. Allongez-la et surélevez légèrement les jambes");
        heatStroke.add("3. Retirez les vêtements superflus");
        heatStroke.add("4. Refroidissez avec de l'eau, ventilateur, serviettes humides");
        heatStroke.add("5. Ne donnez pas de médicaments contre la fièvre");
        heatStroke.add("6. Donnez de l'eau fraîche si la personne est consciente et peut boire");
        heatStroke.add("7. Surveillez les signes vitaux (respiration, pouls)");
        heatStroke.add("8. Appelez les secours (190) si : confusion, convulsions, température >40°C");
        firstAidData.put("🌡️ Coup de Chaleur", heatStroke);
        firstAidTitles.add("🌡️ Coup de Chaleur");

        // Crise d'épilepsie
        List<String> seizure = new ArrayList<>();
        seizure.add("1. Éloignez les objets dangereux autour de la personne");
        seizure.add("2. NE mettez RIEN dans la bouche");
        seizure.add("3. NE tentez PAS de retenir les mouvements");
        seizure.add("4. Protégez la tête avec quelque chose de mou");
        seizure.add("5. Notez l'heure de début de la crise");
        seizure.add("6. Après la crise, placez en Position Latérale de Sécurité");
        seizure.add("7. Restez avec la personne jusqu'à récupération complète");
        seizure.add("8. Appelez les secours (190) si : première crise, crise >5 minutes, difficultés respiratoires");
        firstAidData.put("⚡ Crise d'Épilepsie", seizure);
        firstAidTitles.add("⚡ Crise d'Épilepsie");

        // Intoxication
        List<String> poisoning = new ArrayList<>();
        poisoning.add("1. Éloignez la personne de la source d'intoxication si possible");
        poisoning.add("2. Identifiez le produit ingéré (conservez l'emballage)");
        poisoning.add("3. NE faites PAS vomir");
        poisoning.add("4. NE donnez PAS à boire (sauf indication contraire des secours)");
        poisoning.add("5. Appelez le Centre Anti-Poison ou les secours (190)");
        poisoning.add("6. Donnez toutes les informations : produit, quantité, heure d'ingestion");
        poisoning.add("7. Surveillez les signes vitaux (respiration, conscience)");
        poisoning.add("8. Suivez les instructions des professionnels au téléphone");
        firstAidData.put("☠️ Intoxication", poisoning);
        firstAidTitles.add("☠️ Intoxication");
    }

    private void setupExpandableListView() {
        FirstAidExpandableListAdapter adapter = new FirstAidExpandableListAdapter(
                requireContext(),
                firstAidTitles,
                firstAidData
        );
        binding.expandableListView.setAdapter(adapter);

        // Développer le premier groupe par défaut
        binding.expandableListView.expandGroup(0);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}