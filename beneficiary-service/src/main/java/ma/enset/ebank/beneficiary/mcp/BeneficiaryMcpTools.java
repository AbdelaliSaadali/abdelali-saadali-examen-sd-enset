package ma.enset.ebank.beneficiary.mcp;

import lombok.AllArgsConstructor;
import ma.enset.ebank.beneficiary.query.dtos.BeneficiaryResponseDTO;
import ma.enset.ebank.beneficiary.query.queries.GetAllBeneficiariesQuery;
import ma.enset.ebank.beneficiary.query.queries.GetBeneficiaryByIdQuery;
import ma.enset.ebank.beneficiary.query.queries.SearchBeneficiariesQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * MCP tools exposed to the AI agent. They only use the query side (QueryGateway),
 * so the assistant can read beneficiaries but never change them.
 */
@Component
@AllArgsConstructor
public class BeneficiaryMcpTools {
    private final QueryGateway queryGateway;

    @McpTool(name = "listBeneficiaries",
            description = "List all the beneficiaries of the bank customer with id, first name, last name, RIB and person type (PHYSIQUE or MORALE)")
    public List<BeneficiaryResponseDTO> listBeneficiaries() {
        return queryGateway.query(new GetAllBeneficiariesQuery(),
                ResponseTypes.multipleInstancesOf(BeneficiaryResponseDTO.class)).join();
    }

    @McpTool(name = "getBeneficiaryById", description = "Get the details of one beneficiary from its identifier")
    public BeneficiaryResponseDTO getBeneficiaryById(
            @McpToolParam(description = "The beneficiary identifier (UUID)") String id) {
        return queryGateway.query(new GetBeneficiaryByIdQuery(id),
                ResponseTypes.instanceOf(BeneficiaryResponseDTO.class)).join();
    }

    @McpTool(name = "searchBeneficiaries",
            description = "Search beneficiaries whose first name, last name or RIB contains a keyword")
    public List<BeneficiaryResponseDTO> searchBeneficiaries(
            @McpToolParam(description = "Part of a name or of a RIB, case insensitive") String keyword) {
        return queryGateway.query(new SearchBeneficiariesQuery(keyword),
                ResponseTypes.multipleInstancesOf(BeneficiaryResponseDTO.class)).join();
    }
}
