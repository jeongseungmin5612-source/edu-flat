package model;

public class Chart {
    // JFreeChart 등의 실제 차트 객체를 래핑하거나 데이터를 담는 클래스
    private Object chartData;

    public Chart() {}

    public Object getChartData() { return chartData; }
    public void setChartData(Object chartData) { this.chartData = chartData; }
}