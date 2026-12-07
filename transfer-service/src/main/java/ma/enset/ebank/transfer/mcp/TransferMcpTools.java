package ma.enset.ebank.transfer.mcp;

import lombok.AllArgsConstructor;
import ma.enset.ebank.common.enums.TransferStatus;
import ma.enset.ebank.transfer.query.dtos.TransferResponseDTO;
import ma.enset.ebank.transfer.query.queries.GetAllTransfersQuery;
import ma.enset.ebank.transfer.query.queries.GetTransferByIdQuery;
import ma.enset.ebank.transfer.query.queries.GetTransfersByBeneficiaryQuery;
import ma.enset.ebank.transfer.query.queries.GetTransfersByStatusQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

/** Read-only MCP tools over the transfers read model (query side of CQRS). */
@Component
@AllArgsConstructor
public class TransferMcpTools {
    private final QueryGateway queryGateway;

    @McpTool(name = "listTransfers",
            description = "List all the transfers (most recent first) with beneficiary, source RIB, amount in DH, description, date, type (NORMAL or INSTANT) and status")
    public List<TransferResponseDTO> listTransfers() {
        return queryGateway.query(new GetAllTransfersQuery(),
                ResponseTypes.multipleInstancesOf(TransferResponseDTO.class)).join();
    }

    @McpTool(name = "getTransferById", description = "Get the details of one transfer from its identifier")
    public TransferResponseDTO getTransferById(
            @McpToolParam(description = "The transfer identifier (UUID)") String id) {
        return queryGateway.query(new GetTransferByIdQuery(id),
                ResponseTypes.instanceOf(TransferResponseDTO.class)).join();
    }

    @McpTool(name = "getTransfersByBeneficiary", description = "List the transfers sent to a given beneficiary")
    public List<TransferResponseDTO> getTransfersByBeneficiary(
            @McpToolParam(description = "The beneficiary identifier (UUID)") String beneficiaryId) {
        return queryGateway.query(new GetTransfersByBeneficiaryQuery(beneficiaryId),
                ResponseTypes.multipleInstancesOf(TransferResponseDTO.class)).join();
    }

    @McpTool(name = "getTransfersByStatus", description = "List the transfers having a given status")
    public List<TransferResponseDTO> getTransfersByStatus(
            @McpToolParam(description = "One of PENDING, EXECUTED, REJECTED, CANCELED") TransferStatus status) {
        return queryGateway.query(new GetTransfersByStatusQuery(status),
                ResponseTypes.multipleInstancesOf(TransferResponseDTO.class)).join();
    }
}
