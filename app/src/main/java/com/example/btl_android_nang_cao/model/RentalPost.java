package com.example.btl_android_nang_cao.model;

import com.google.firebase.Timestamp;

import java.util.ArrayList;
import java.util.List;

public class RentalPost {

    private String id;
    private String title;
    private double price;
    private String address;
    private String district;
    private double area;
    private String description;
    private String postType;
    private List<String> imageUrls;
    private String panorama360Url;
    private String thumbnailUrl;
    private String ownerId;
    private String ownerName;
    private String ownerPhone;
    private double latitude;
    private double longitude;
    private String status;
    private boolean active;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public RentalPost() {
        imageUrls = new ArrayList<>();
        panorama360Url = "";
        thumbnailUrl = "";
        postType = "RENT";
        status = "ACTIVE";
        active = true;
    }

    public RentalPost(String id,
                      String title,
                      double price,
                      String address,
                      String district,
                      double area,
                      String description,
                      String postType,
                      List<String> imageUrls,
                      String panorama360Url,
                      String thumbnailUrl,
                      String ownerId,
                      String ownerName,
                      boolean active,
                      Timestamp createdAt,
                      Timestamp updatedAt) {
        this.id = id;
        this.title = title;
        this.price = price;
        this.address = address;
        this.district = district;
        this.area = area;
        this.description = description;
        this.postType = postType != null ? postType : "RENT";
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.imageUrls = imageUrls != null ? imageUrls : new ArrayList<>();
        this.panorama360Url = panorama360Url != null ? panorama360Url : "";
        this.thumbnailUrl = thumbnailUrl != null ? thumbnailUrl : "";
        this.ownerId = ownerId;
        this.ownerName = ownerName;
        this.active = active;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public double getArea() {
        return area;
    }

    public void setArea(double area) {
        this.area = area;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getImageUrls() {
        return imageUrls;
    }

    public void setImageUrls(List<String> imageUrls) {
        this.imageUrls = imageUrls != null ? imageUrls : new ArrayList<>();
    }

    public String getPanorama360Url() {
        return panorama360Url;
    }

    public void setPanorama360Url(String panorama360Url) {
        this.panorama360Url = panorama360Url != null ? panorama360Url : "";
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl != null ? thumbnailUrl : "";
    }

    public String getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(String ownerId) {
        this.ownerId = ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public String getOwnerPhone() {
        return ownerPhone;
    }

    public void setOwnerPhone(String ownerPhone) {
        this.ownerPhone = ownerPhone;
    }

    public String getPostType() {
        return postType;
    }

    public void setPostType(String postType) {
        this.postType = postType != null ? postType : "RENT";
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }
}
