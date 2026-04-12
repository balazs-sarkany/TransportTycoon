package hu.elte.sztech.azulejos.core;

public class Timer
{
    private float elapsedSeconds = 0f;
    private TimeStat status = TimeStat.PAUSED;

    public void update(float delta) {
        if (status == TimeStat.PAUSED) return;
        switch (status) {
            case NORMAL:   elapsedSeconds += delta; break;
            case FAST_2X:  elapsedSeconds += delta * 2f; break;
            case FAST_4X:  elapsedSeconds += delta * 4f; break;
        }
    }

    public String getFormattedTime() {
        int total   = (int) elapsedSeconds;
        int minutes = total / 60;
        int seconds = total % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    public long getTime()
    {
        return (long) elapsedSeconds;
    }

    public TimeStat getStatus() {
        return status;
    }

    public void setStatus(TimeStat s)
    {
        this.status = s;
    }

    public void reset(){
        elapsedSeconds = 0f;
    }

}
