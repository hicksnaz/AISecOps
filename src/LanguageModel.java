package aisecops;

import java.time.LocalDate;

/**
 * A large language model application, like a chatbot or writing assistant.
 */
public class LanguageModel extends AIAsset {
    private String provider;         // who supplies the model, e.g. "Self-hosted" or a vendor
    private boolean publicFacing;    // can anyone on the internet talk to it?
    private boolean toolAccess;      // can it take actions, like sending email or running searches?

    public LanguageModel(int id, String name, int ownerId, String description, String version,
                         String dataSensitivity, String status, LocalDate deployedDate,
                         String provider, boolean publicFacing, boolean toolAccess) {
        super(id, name, ownerId, description, version, dataSensitivity, status, deployedDate);
        this.provider = provider;
        this.publicFacing = publicFacing;
        this.toolAccess = toolAccess;
    }

    @Override
    public String getType() {
        return "LLM";
    }

    // every LLM can be prompt-injected (10), public access adds 20, tool access adds 25
    @Override
    protected int extraRisk() {
        int risk = 10;
        if (publicFacing) risk += 20;
        if (toolAccess) risk += 25;
        return risk;
    }

    @Override
    public String getExtraDetails() {
        return "Provider       : " + provider + "\n  Public facing  : " + (publicFacing ? "Yes" : "No")
                + "\n  Tool access    : " + (toolAccess ? "Yes" : "No");
    }

    @Override
    public String toFileString() {
        return "LLM|" + baseFileString() + "|" + provider + "|" + publicFacing + "|" + toolAccess;
    }

    public String getProvider() { return provider; }
    public boolean isPublicFacing() { return publicFacing; }
    public boolean hasToolAccess() { return toolAccess; }
    public void setPublicFacing(boolean publicFacing) { this.publicFacing = publicFacing; }
    public void setToolAccess(boolean toolAccess) { this.toolAccess = toolAccess; }
}
