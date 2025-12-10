package agenda;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Termination {
    private final LocalDate myStart;
    private final ChronoUnit myFrequency;
    private final LocalDate myTerminationDate;
    private final long myNumberOfOccurrences;

    /**
     * Constructs a termination at a given date
     */
    public Termination(LocalDate start, ChronoUnit frequency, LocalDate terminationInclusive) {
        this.myStart = start;
        this.myFrequency = frequency;
        this.myTerminationDate = terminationInclusive;
        
        // Calcul du nombre d'occurrences à partir de la date de terminaison
        // Ex: entre 1 Nov et 5 Jan (ChronoUnit.WEEKS) -> 9 semaines complètes + 1ère occurrence = 10
        long diff = frequency.between(start, terminationInclusive);
        this.myNumberOfOccurrences = diff + 1;
    }

    /**
     * Constructs a fixed termination event ending after a number of iterations
     */
    public Termination(LocalDate start, ChronoUnit frequency, long numberOfOccurrences) {
        this.myStart = start;
        this.myFrequency = frequency;
        this.myNumberOfOccurrences = numberOfOccurrences;
        
        // Calcul de la date de terminaison à partir du nombre d'occurrences
        // L'événement a lieu 'n' fois, donc le décalage à appliquer est 'n-1'
        this.myTerminationDate = start.plus(numberOfOccurrences - 1, frequency);
    }

    public LocalDate terminationDateInclusive() {
        return myTerminationDate;
    }

    public long numberOfOccurrences() {
        return myNumberOfOccurrences;
    }
}