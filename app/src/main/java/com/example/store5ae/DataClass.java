package com.example.store5ae;

public class DataClass {
        private String dataTitle;
        private String dataDesc;
        private String dataLang;
        private String dataCategory;
        private String dataPrice;
        private String dataImage;
        private String key;
        public DataClass(String dataTitle, String dataDesc, String dataLang, String dataCategory, String dataPrice, String dataImage) {
            this.dataTitle = dataTitle;
            this.dataDesc = dataDesc;
            this.dataLang = dataLang;
            this.dataCategory = dataCategory;
            this.dataPrice = dataPrice;
            this.dataImage = dataImage;
        }
    public String getDataTitle() {
        return dataTitle;
    }
    public String getDataDesc() {
        return dataDesc;
    }
    public String getDataLang() {
        return dataLang;
    }
    public String getDataImage() {
        return dataImage;
    }
    public String getDataPrice() {
        return dataPrice;
    }
    public String getKey() {
        return key;
    }
    public String getDataCategory() {
        return dataCategory;
    }
    public void setKey(String key) {
        this.key = key;
    }
    public DataClass(){
}
}
