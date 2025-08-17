package food;

public class DataFoodClass {
    private String dataFoodTitle;
    private String dataFoodImage;
    private String getDataFoodPrice;
    private String key;

    public DataFoodClass(String dataFoodTitle, String dataFoodImage, String getDataFoodPrice) {
        this.dataFoodTitle = dataFoodTitle;
        this.dataFoodImage = dataFoodImage;
        this.getDataFoodPrice = getDataFoodPrice;
    }
    public String getDataFoodTitle() {
        return dataFoodTitle;
    }

    public String getDataFoodImage() {
        return dataFoodImage;
    }

    public String getGetDataFoodPrice() {
        return getDataFoodPrice;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public DataFoodClass(){}
}