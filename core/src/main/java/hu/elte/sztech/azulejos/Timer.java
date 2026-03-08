package hu.elte.sztech.azulejos;

public class Timer
{
    private long startTime;
    private long elapsedTime;
    private TimeStat status;

    public long getTime()
    {
        return 0;
    }

    public TimeStat getStatus() {
        return status;
    }

    public void setStatus(TimeStat s)
    {
        this.status = s;
    }

    public void reset(){}

}
