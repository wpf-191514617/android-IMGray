package im.rightkinghts.network;

import java.util.List;

public class DOHBean {
    private int Status;
    private boolean TC;
    private boolean RD;
    private boolean RA;
    private boolean AD;
    private boolean CD;
    private List<Question> Question;
    private List<Answer> Answer;
    public void setStatus(int Status) {
        this.Status = Status;
    }
    public int getStatus() {
        return Status;
    }

    public void setTC(boolean TC) {
        this.TC = TC;
    }
    public boolean getTC() {
        return TC;
    }

    public void setRD(boolean RD) {
        this.RD = RD;
    }
    public boolean getRD() {
        return RD;
    }

    public void setRA(boolean RA) {
        this.RA = RA;
    }
    public boolean getRA() {
        return RA;
    }

    public void setAD(boolean AD) {
        this.AD = AD;
    }
    public boolean getAD() {
        return AD;
    }

    public void setCD(boolean CD) {
        this.CD = CD;
    }
    public boolean getCD() {
        return CD;
    }

    public void setQuestion(List<Question> Question) {
        this.Question = Question;
    }
    public List<Question> getQuestion() {
        return Question;
    }

    public void setAnswer(List<Answer> Answer) {
        this.Answer = Answer;
    }
    public List<Answer> getAnswer() {
        return Answer;
    }

    class Question {

        private String name;
        private int type;
        public void setName(String name) {
            this.name = name;
        }
        public String getName() {
            return name;
        }

        public void setType(int type) {
            this.type = type;
        }
        public int getType() {
            return type;
        }

    }

    class Answer {

        private String name;
        private int type;
        private int TTL;
        private String Expires;
        private String data;
        public void setName(String name) {
            this.name = name;
        }
        public String getName() {
            return name;
        }

        public void setType(int type) {
            this.type = type;
        }
        public int getType() {
            return type;
        }

        public void setTTL(int TTL) {
            this.TTL = TTL;
        }
        public int getTTL() {
            return TTL;
        }

        public void setExpires(String Expires) {
            this.Expires = Expires;
        }
        public String getExpires() {
            return Expires;
        }

        public void setData(String data) {
            this.data = data;
        }
        public String getData() {
            return data;
        }

    }
}
