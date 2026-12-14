import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Read web server data and analyse hourly access patterns.
 * 
 * @author David J. Barnes and Michael Kölling.
 * @version    2016.02.29
 */
public class LogAnalyzer
{
    // Where to calculate the hourly access counts.
    private int[] hourCounts;
    private int[] dayCounts;
    private int[] monthCounts;
    private Set<Integer> years;
    private int maxDay;
    // Use a LogfileReader to access the data.
    private LogfileReader reader;

    /**
     * Create an object to analyze hourly web accesses.
     */
    public LogAnalyzer()
    { 
        // Create the array object to hold the hourly
        // access counts.
        hourCounts = new int[24];
        dayCounts = new int[31];
        monthCounts = new int[12];
        years = new HashSet<>();
        maxDay = 28;
        // Create the reader to obtain the data.
        reader = new LogfileReader();
    }

    /**
     * Create an object to analyze a specified log file.
     * @param filename The log file name.
     */
    public LogAnalyzer(String filename)
    {
        hourCounts = new int[24];
        dayCounts = new int[31];
        monthCounts = new int[12];
        years = new HashSet<>();
        maxDay = 28;
        reader = new LogfileReader(filename);
    }

    /**
     * Analyze the hourly access data from the log file.
     */
    public void analyzeHourlyData()
    {
        Arrays.fill(hourCounts, 0);
        Arrays.fill(dayCounts, 0);
        Arrays.fill(monthCounts, 0);
        years.clear();
        maxDay = 28;
        reader.reset();

        while(reader.hasNext()) {
            LogEntry entry = reader.next();
            int hour = entry.getHour();
            int day = entry.getDay();
            int month = entry.getMonth();
            int year = entry.getYear();

            hourCounts[hour]++;
            if(day >= 1 && day <= 31) {
                dayCounts[day - 1]++;
                if(day > maxDay) {
                    maxDay = day;
                }
            }
            if(month >= 1 && month <= 12) {
                monthCounts[month - 1]++;
            }
            years.add(year);
        }
    }

    /**
     * Return the total number of accesses.
     * @return Total accesses.
     */
    public int numberOfAccesses()
    {
        int total = 0;
        for(int count : hourCounts) {
            total += count;
        }
        return total;
    }

    /**
     * Return the busiest hour.
     * @return The busiest hour (0-23).
     */
    public int busiestHour()
    {
        int busiest = 0;
        for(int hour = 1; hour < hourCounts.length; hour++) {
            if(hourCounts[hour] > hourCounts[busiest]) {
                busiest = hour;
            }
        }
        return busiest;
    }

    /**
     * Return the quietest hour.
     * @return The quietest hour (0-23).
     */
    public int quietestHour()
    {
        int quietest = 0;
        for(int hour = 1; hour < hourCounts.length; hour++) {
            if(hourCounts[hour] < hourCounts[quietest]) {
                quietest = hour;
            }
        }
        return quietest;
    }

    /**
     * Return the start of the busiest two-hour period.
     * @return Starting hour (0-23).
     */
    public int busiestTwoHour()
    {
        int busiestStart = 0;
        int maxCount = hourCounts[0] + hourCounts[1];

        for(int hour = 1; hour < hourCounts.length; hour++) {
            int nextHour = (hour + 1) % hourCounts.length;
            int twoHourCount = hourCounts[hour] + hourCounts[nextHour];
            if(twoHourCount > maxCount) {
                maxCount = twoHourCount;
                busiestStart = hour;
            }
        }
        return busiestStart;
    }

    /**
     * Return the quietest day.
     * @return The quietest day.
     */
    public int quietestDay()
    {
        int quietest = 0;
        for(int i = 1; i < maxDay; i++) {
            if(dayCounts[i] < dayCounts[quietest]) {
                quietest = i;
            }
        }
        return quietest + 1;
    }

    /**
     * Return the busiest day.
     * @return The busiest day.
     */
    public int busiestDay()
    {
        int busiest = 0;
        for(int i = 1; i < maxDay; i++) {
            if(dayCounts[i] > dayCounts[busiest]) {
                busiest = i;
            }
        }
        return busiest + 1;
    }

    /**
     * Return total accesses per month.
     * @return Monthly access counts.
     */
    public int[] totalAccessesPerMonth()
    {
        return Arrays.copyOf(monthCounts, monthCounts.length);
    }

    /**
     * Return the quietest month.
     * @return The quietest month (1-12).
     */
    public int quietestMonth()
    {
        int quietest = 0;
        for(int i = 1; i < monthCounts.length; i++) {
            if(monthCounts[i] < monthCounts[quietest]) {
                quietest = i;
            }
        }
        return quietest + 1;
    }

    /**
     * Return the busiest month.
     * @return The busiest month (1-12).
     */
    public int busiestMonth()
    {
        int busiest = 0;
        for(int i = 1; i < monthCounts.length; i++) {
            if(monthCounts[i] > monthCounts[busiest]) {
                busiest = i;
            }
        }
        return busiest + 1;
    }

    /**
     * Return average accesses per month.
     * @return Monthly average counts.
     */
    public double[] averageAccessesPerMonth()
    {
        int numYears = Math.max(1, years.size());
        double[] averages = new double[monthCounts.length];
        for(int i = 0; i < monthCounts.length; i++) {
            averages[i] = (double) monthCounts[i] / numYears;
        }
        return averages;
    }

    /**
     * Print the hourly counts.
     * These should have been set with a prior
     * call to analyzeHourlyData.
     */
    public void printHourlyCounts()
    {
        System.out.println("Hr: Count");
        for(int hour = 0; hour < hourCounts.length; hour++) {
            System.out.println(hour + ": " + hourCounts[hour]);
        }
    }
    
    /**
     * Print the lines of data read by the LogfileReader
     */
    public void printData()
    {
        reader.printData();
    }
}