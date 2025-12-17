package scanning.biz.thread;


import scanning.biz.thread.model.EventModel;

import java.util.concurrent.LinkedBlockingQueue;

/**
 * Event queue for processing scanned transaction data
 */
public class EventQueue {

    /**
     * Event queue
     */
    private LinkedBlockingQueue<EventModel> linkedBlockingQueue = new LinkedBlockingQueue<>();

    public LinkedBlockingQueue<EventModel> getLinkedBlockingQueue() {
        return linkedBlockingQueue;
    }

    public void add(EventModel eventModel){
        linkedBlockingQueue.add(eventModel);
    }
}
