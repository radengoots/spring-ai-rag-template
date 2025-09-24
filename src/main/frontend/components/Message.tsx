import { Markdown } from "@vaadin/react-components";

export interface MessageItem {
	role: 'user' | 'assistant';
	content: string;
	mediaUrl?: string; // optional, only present if user uploaded an image
}

interface MessageProps {
	message: MessageItem;
}

export default function Message({ message }: MessageProps) {
	return (
		<div className="mb-l">
			<div className="font-bold">
				{message.role === 'user' ? '🧑‍💻 You' : '🤖 Assistant'}
			</div>
			<div>
				<Markdown>{message.content}</Markdown>

				{message.mediaUrl && (
					<div className="inline-block relative mt-2 group">
						{/* Fixed container to prevent layout shifts */}
						<div
							className="flex items-center justify-center rounded border bg-gray-100 cursor-zoom-in overflow-hidden"
							style={{ width: 85, height: 85 }}
						>
							{/* Image maintains aspect ratio, fits within container */}
							<img
								src={message.mediaUrl}
								alt="uploaded"
								className="max-w-full max-h-full object-contain transition-transform duration-150 group-hover:scale-105"
							/>
						</div>
					</div>
				)}
			</div>
		</div>
	)
};