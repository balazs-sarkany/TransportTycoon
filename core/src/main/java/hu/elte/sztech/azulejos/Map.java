package hu.elte.sztech.azulejos;

import java.util.ArrayList;
import java.util.List;

public class Map
{
    private Tile[][] tiles;
    private int width;
    private int height;
    private List<City> cities;
    private List<Facility> facilities;
    private List<Forest> forests;
    private List<Vehicle> vehicles;

    public Map(int width, int height)
    {
        this.width = width;
        this.height = height;
        tiles = new Tile[width][height];

        cities = new ArrayList<>();
        facilities = new ArrayList<>();
        forests = new ArrayList<>();
        vehicles = new ArrayList<>();
    }

    public Tile getTile(int x, int y)
    {
        if (x >= 0 && x < width && y >= 0 && y < height)
        {
            return tiles[x][y];
        }
        return null;
    }

    public List<Tile> getNeighbors(Tile tile)
    {
        // TODO
        return new ArrayList<>();
    }

    public List<Tile> findShortestPath(BusStop from, BusStop to)
    {
        // TODO
        return new ArrayList<>();
    }
}
