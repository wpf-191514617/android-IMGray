package im.rightkinghts.messenger.utils;

public class TaskQueue<T> {
    private DataNode pHeader = null, pTail = null;
    private int miCount = 0;

    public synchronized boolean inputQueue(T tMember){
        if(tMember == null){
            return false;
        }
        DataNode dataNode = new DataNode(tMember);
        if(miCount == 0) {
            pHeader = dataNode;
            pTail = dataNode;
        }else{
            pTail.mNextNode = dataNode;
        }
        pTail = dataNode;
        miCount++;
        return true;
    }

    public synchronized T getQueueTask(){
        DataNode dataNode = null;
        if(pHeader != null) {
            dataNode = pHeader;
            pHeader = dataNode.mNextNode;
            dataNode.mNextNode = null;
            miCount--;
        }
        if(dataNode != null)
            return dataNode.mData;
        else
            return null;
    }

    public synchronized void cleanQueue(){
        DataNode dataNode = null;
        while (pHeader != null){
            dataNode = pHeader;
            pHeader = dataNode.mNextNode;
            dataNode.mNextNode = null;
        }
        miCount = 0;
    }

    public int getQueueSize() {
        return miCount;
    }

    private class DataNode{
        private T mData;
        private DataNode mNextNode;
        public DataNode(T t){
            mData = t;
            mNextNode = null;
        }
    }
}

