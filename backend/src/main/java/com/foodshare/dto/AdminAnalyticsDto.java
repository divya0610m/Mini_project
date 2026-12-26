package com.foodshare.dto;

import java.util.Map;

public class AdminAnalyticsDto {
    private ImpactReportDto impact;
    private long totalUsers;
    private long totalDonors;
    private long totalReceivers;
    private long totalVolunteers;
    private long pendingNgoVerifications;
    private Map<String, Long> donationsByStatus;

    public AdminAnalyticsDto() {}

    public ImpactReportDto getImpact() { return impact; }
    public void setImpact(ImpactReportDto impact) { this.impact = impact; }

    public long getTotalUsers() { return totalUsers; }
    public void setTotalUsers(long totalUsers) { this.totalUsers = totalUsers; }

    public long getTotalDonors() { return totalDonors; }
    public void setTotalDonors(long totalDonors) { this.totalDonors = totalDonors; }

    public long getTotalReceivers() { return totalReceivers; }
    public void setTotalReceivers(long totalReceivers) { this.totalReceivers = totalReceivers; }

    public long getTotalVolunteers() { return totalVolunteers; }
    public void setTotalVolunteers(long totalVolunteers) { this.totalVolunteers = totalVolunteers; }

    public long getPendingNgoVerifications() { return pendingNgoVerifications; }
    public void setPendingNgoVerifications(long pendingNgoVerifications) { this.pendingNgoVerifications = pendingNgoVerifications; }

    public Map<String, Long> getDonationsByStatus() { return donationsByStatus; }
    public void setDonationsByStatus(Map<String, Long> donationsByStatus) { this.donationsByStatus = donationsByStatus; }
}
