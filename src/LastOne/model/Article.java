package LastOne.model;
import java.util.ArrayList;
import java.util.List;

// Assuming Observer and Observable interfaces are defined elsewhere in LastOne.view
import LastOne.view.*; 

public class Article implements Observable {
    protected double price = 0;
    protected String name;
    private List<Observer> observers; //Injection

    public Article(double p , String n) {
        this.price = p;
        this.name=n;
        this.observers = new ArrayList<>();
    }
    public String getName(){
        return this.name;
    }
    public double getPrice() {
        return price;
    }
    public void setPrice(double amount){
        this.price=amount;
        this.notifyAllObservers();
    }

    /*public void setPrice(double price) {
        this.price = price;
        notifyAllObservers();
    }*/

        public void addPrice(double amount){
            this.price+=amount;
            this.notifyAllObservers();
        }
        public void reducePrice(double amount){
            this.price-=amount;
            this.notifyAllObservers();
        }

    @Override
    public void addObservers(Observer obs) {
        if (obs != null && !this.observers.contains(obs)) {
            this.observers.add(obs);
        } else {
            if (obs == null) {
                throw new IllegalArgumentException("Observer cannot be null.");
            }
        }
    }

    @Override
    public void removeObserver(Observer obs) {
        if (obs != null) {
            this.observers.remove(obs);
        }
    }

    @Override
    public void notifyAllObservers() {
        for (Observer obs : this.observers) {
            obs.update(this); 
        }
    }
}