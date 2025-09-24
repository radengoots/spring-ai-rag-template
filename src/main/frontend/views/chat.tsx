import { Button, MessageInput } from "@vaadin/react-components"
import { RagEndpoint } from "Frontend/generated/endpoints";
import { useEffect, useRef, useState } from "react";
import { nanoid } from "nanoid";
import { MessageItem } from "Frontend/components/Message";
import MessageList from "Frontend/components/MessageList";

export default function Chat() {
	const [chatId] = useState(nanoid);
	const [working, setWorking] = useState(false);
	const [messages, setMessages] = useState<MessageItem[]>([{
		role: 'assistant',
		content: 'Welcome to LatentGOLD assistant! How can I help you?'
	}]);
	
	const [file, setFile] = useState<File | null>(null);       // file chosen by user
	const [previewUrl, setPreviewUrl] = useState<string | null>(null); // stable object URL
	const fileInputRef = useRef<HTMLInputElement | null>(null);
	
	useEffect(() => {
		if (!file) {
			setPreviewUrl(null);
			return;
		}
		const url = URL.createObjectURL(file);
		setPreviewUrl(url);
		return () => {
			URL.revokeObjectURL(url);
		};
	}, [file]);

	function addMessage(message: MessageItem) {
		setMessages(prev => [...prev, message]);
	}
	
	function handleFileChange(e: React.ChangeEvent<HTMLInputElement>) {
		if (e.target.files && e.target.files[0]) {
			setFile(e.target.files[0]);
		}
	}

	async function sendMessage(message: string) {
		if (!message && !file) return;
		
		setWorking(true);
		
		addMessage({
			role: 'user',
			content: message,
			mediaUrl: previewUrl ?? undefined, // show thumbnail in chat
		});
		

		try {
			const response = await RagEndpoint.chatWithTools(message, chatId, file ?? undefined);
			addMessage({
				role: 'assistant',
				content: response,
			});
		} catch (error) {
			console.error('Error sending message:', error);
			addMessage({
				role: 'assistant',
				content: 'Sorry, there was an error processing your message.'
			});
		} finally {
			setFile(null); // reset file after sending
			setWorking(false);
		}
	}

	return (
		<div className="flex flex-col h-full p-4 bg-gray-100 rounded-lg shadow-md">
			<h3 className="text-xl font-semibold text-gray-800 mb-4">Chat Bot</h3>
			
			<div className="flex-grow overflow-y-auto mb-4 border-t border-b border-gray-300 py-2">
				<MessageList messages={messages} />
			</div>
			
			<div className="flex items-center gap-2">
				{/* Hidden file input */}
				<input 
					type="file" 
					accept="image/*"
					ref={fileInputRef} 
					className="hidden" 
					onChange={handleFileChange} 
				/>
				
				{/* Attach button: shows thumbnail when previewUrl exists (fixed size, won't stretch) */}
				<Button
				  disabled={working}
				  onClick={() => (file ? setFile(null) : fileInputRef.current?.click())}
				  className="flex-none p-0"
				  style={{
				    width: previewUrl ? "3rem" : "2.25rem", // Larger when showing preview
				    height: previewUrl ? "3rem" : "2.25rem",
				  }}
				  aria-label={file ? "Remove attachment" : "Attach file"}
				>
				  {previewUrl ? (
				    <img
				      src={previewUrl}
				      alt="attachment preview"
				      className="w-full h-full object-cover rounded-md"
				    />
					
				  ) : (
				    <span className="flex items-center justify-center w-full h-full">📎</span>
				  )}
				</Button>

				<MessageInput 
					disabled={working}
					className="flex-1 min-w-0"
					onSubmit={e => sendMessage(e.detail.value)} 
				/>
			</div>
		</div>
	)
}