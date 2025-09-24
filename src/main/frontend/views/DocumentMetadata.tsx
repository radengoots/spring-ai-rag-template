import { AutoCrud } from "@vaadin/hilla-react-crud"
import { DocumentMetadataService } from "Frontend/generated/endpoints";
import DocumentMetadataModel from "Frontend/generated/io/github/radengoots/springai/ragtemplate/model/DocumentMetadataModel";

export default function DocumentMetadata() {
	return(
		<AutoCrud service={DocumentMetadataService} model={DocumentMetadataModel}></AutoCrud>
	);
}