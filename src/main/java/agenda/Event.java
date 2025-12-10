package agenda;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime; // Import ajouté
import java.time.temporal.ChronoUnit;
import java.time.temporal.UnsupportedTemporalTypeException;

public class Event {

    private String myTitle;
    private LocalDateTime myStart;
    private Duration myDuration;
    private Repetition myRepetition = null;

    public Event(String title, LocalDateTime start, Duration duration) {
        this.myTitle = title;
        this.myStart = start;
        this.myDuration = duration;
    }

    // Dans Event.java

    public String getTitle() {
        return myTitle;
    }

    public LocalDateTime getStart() {
        return myStart;
    }

    public LocalDateTime getEnd() {
        return myStart.plus(myDuration);
    }

    public Repetition getRepetition() {
        return myRepetition;
    }

    public void setRepetition(ChronoUnit frequency) {
        this.myRepetition = new Repetition(frequency);
    }
    
    public void addException(LocalDate date) {
        if (myRepetition != null) {
            myRepetition.addException(date);
        }
    }
    
    public void setTermination(LocalDate terminationDate) {
        if (myRepetition != null) {
            Termination termination = new Termination(myStart.toLocalDate(), myRepetition.getFrequency(), terminationDate);
            myRepetition.setTermination(termination);
        }
    }
    
    public void setTermination(long numberOfOccurrences) {
        if (myRepetition != null) {
            Termination termination = new Termination(myStart.toLocalDate(), myRepetition.getFrequency(), numberOfOccurrences);
            myRepetition.setTermination(termination);
        }
    }
    
    /**
     * Calcule si l'événement (répétitif ou non) a lieu un jour donné
     */
    public boolean isInDay(LocalDate day) {
        LocalDate startDate = myStart.toLocalDate();
        
        // 1. Événement non répétitif (simple)
        if (myRepetition == null) {
            
            // Calcul de la date de fin CORRECT : utilise LocalDateTime pour ajouter la durée
            LocalDateTime endDateTime = myStart.plus(myDuration);
            LocalDate endDate = endDateTime.toLocalDate(); 
            
            // L'événement a lieu si 'day' est entre le jour de début (inclus) et le jour de fin (inclus).
            return !day.isBefore(startDate) && !day.isAfter(endDate);
        }

        // 2. Événement répétitif
        
        // Il ne peut pas avoir lieu avant le jour de début
        if (day.isBefore(startDate)) {
            return false;
        }
        
        // Vérifie la terminaison
        if (myRepetition.getTermination() != null) {
            LocalDate terminationDate = myRepetition.getTermination().terminationDateInclusive();
            
            // L'événement ne se produit pas après la date de terminaison
            // On vérifie seulement si le jour est APRÈS la dernière date de début d'occurrence
            if (day.isAfter(terminationDate.plusDays(1))) {
                return false;
            }
        }
        
        // Vérifie la fréquence
        ChronoUnit frequency = myRepetition.getFrequency();
        long distance = 0;
        
        try {
            // Calcule la distance en unités de fréquence (semaines, jours, mois)
            distance = startDate.until(day, frequency);
        } catch (UnsupportedTemporalTypeException e) {
             // Si 'until' n'est pas supporté (ex: MONTHS pour une date irrégulière),
             // on se rabat sur 'ChronoUnit.between' si nécessaire, mais 'until' est souvent plus précis pour les répétitions.
             distance = frequency.between(startDate, day);
        }
        
        // Vérifie si le jour 'day' est bien un jour d'occurrence basé sur la fréquence
        boolean isOccurrenceDay = (distance >= 0 && distance % 1 == 0 && startDate.plus(distance, frequency).equals(day));
        
        // --- LOGIQUE AJOUTÉE POUR GÉRER LE CHEVAUCHEMENT (POUR LE TEST QUI ÉCHOUE) ---
        
        // 2a. Vérifie si 'day' est le jour d'occurrence (le jour où l'événement commence)
        if (isOccurrenceDay) {
            // Il ne doit pas être une exception
            return !myRepetition.isException(day);
        }

        // 2b. Vérifie si 'day' est le jour suivant une occurrence valide qui chevauche minuit
        
        // On vérifie le jour précédent
        LocalDate previousDay = day.minusDays(1);
        
        long distancePrevious = 0;
        try {
            distancePrevious = startDate.until(previousDay, frequency);
        } catch (UnsupportedTemporalTypeException e) {
            distancePrevious = frequency.between(startDate, previousDay);
        }

        // Est-ce que le jour précédent était un jour d'occurrence valide ?
        boolean isPreviousDayOccurrence = (distancePrevious >= 0 && distancePrevious % 1 == 0 && startDate.plus(distancePrevious, frequency).equals(previousDay));
        
        if (isPreviousDayOccurrence) {
            // Si le jour précédent est une occurrence, vérifions s'il chevauche 'day'
            LocalDateTime occurrenceStart = myStart.plus(distancePrevious, frequency);
            LocalDateTime occurrenceEnd = occurrenceStart.plus(myDuration);
            
            // L'événement se termine sur 'day'
            if (occurrenceEnd.toLocalDate().equals(day)) {
                // Et ce n'est pas une exception (si l'exception est le jour de début de l'occurrence)
                // Le test FixedTerminationEventTest ne spécifie que le jour de début de l'occurrence comme exception
                if (!myRepetition.isException(previousDay)) {
                    
                    // Vérifier si cette occurrence n'est pas elle-même après la date de fin (terminée par date)
                    if (myRepetition.getTermination() != null) {
                        if (previousDay.isAfter(myRepetition.getTermination().terminationDateInclusive())) {
                           return false;
                        }
                    }
                    return true;
                }
            }
        }
        
        return false;
    }
    
    // Méthodes pour les tests
    public long getNumberOfOccurrences() {
        if (myRepetition != null && myRepetition.getTermination() != null) {
            return myRepetition.getTermination().numberOfOccurrences();
        }
        return 1;
    }
    
    public LocalDate getTerminationDate() {
        if (myRepetition != null && myRepetition.getTermination() != null) {
            return myRepetition.getTermination().terminationDateInclusive();
        }
        return null;
    }

    @Override
    public String toString() {
        return "Event [myTitle=" + myTitle + ", myStart=" + myStart + "]";
    }
}