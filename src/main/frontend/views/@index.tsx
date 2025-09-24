import "bootstrap/dist/css/bootstrap.min.css"

import { useState } from "react";
import { nanoid } from "nanoid";


export default function Index() {
	const [chatId] = useState(nanoid)
	return (
		<div className="p-m">
			<h1>Welcome to your new application</h1>
			<p>This is the home view.</p>
			<p>
				You can edit this view in <code>src/main/frontend/views/@index.tsx</code> or by
				activating Copilot by clicking the icon in the lower right corner
			</p>
		</div>
	);
}

