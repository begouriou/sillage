package com.cideco.monitoring.management.specs;

public class SwitchboardProjectSpecifications implements ProjectSpecifications {

	private Integer nbRows;
	
	private SwitchboardType nbModulesByRow;
	
	private String mainMaterial;
	
	private String areaType;
	
	public SwitchboardProjectSpecifications() {}
	
	public SwitchboardProjectSpecifications(Integer nbRows, SwitchboardType nbModulesByRow, String mainMaterial) {
		this.nbRows = nbRows;
		this.nbModulesByRow = nbModulesByRow;
		this.mainMaterial = mainMaterial;
	}

	public Integer getNbRows() {
		return nbRows;
	}

	public void setNbRows(Integer nbRows) {
		this.nbRows = nbRows;
	}

	public SwitchboardType getNbModulesByRow() {
		return nbModulesByRow;
	}

	public void setNbModulesByRow(SwitchboardType nbModulesByRow) {
		this.nbModulesByRow = nbModulesByRow;
	}

	public String getMainMaterial() {
		return mainMaterial;
	}

	public void setMainMaterial(String mainMaterial) {
		this.mainMaterial = mainMaterial;
	}

	public String getAreaType() {
		return areaType;
	}

	public void setAreaType(String areaType) {
		this.areaType = areaType;
	}
	
}
