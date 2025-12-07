package LastOne.model;
import LastOne.view.Observer;
public interface Observable {
public void addObservers(Observer obs);
public void removeObserver(Observer obs);
public void notifyAllObservers();
}
