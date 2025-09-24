import { Button, Markdown, MessageInput, TextField } from "@vaadin/react-components"
import { RagEndpoint } from "Frontend/generated/endpoints";
import { useState } from "react";
import { nanoid } from "nanoid";
import { MessageItem } from "Frontend/components/Message";
import MessageList from "Frontend/components/MessageList";

export default function ChatStream() {
	const [chatId] = useState(nanoid);
	const [working, setWorking] = useState(false);
	const [messages, setMessages] = useState<MessageItem[]>([{
		role: 'assistant',
		content: 'Welcome to LatentGOLD assistant! How can I help you?'
	}]);

	function addMessage(message: MessageItem) {
		setMessages(messages => [...messages, message])
	}

	function appendToLatestMessage(chunk: string) {
		setMessages(messages => {
			const latestMessage = messages[messages.length - 1];
			latestMessage.content += chunk;
			return [...messages.slice(0, -1), latestMessage];
		});
	}

	async function sendMessage(message: string) {
		setWorking(true);
		addMessage({
			role: 'user',
			content: message
		});
		let first = true;
		RagEndpoint.chatWithQnAAdvisor(message, chatId)
			.onNext(token => {
				if (first && token) {
					addMessage({
						role: 'assistant',
						content: token
					});

					first = false;
				} else {
					appendToLatestMessage(token);
				}
			})
			.onError(() => setWorking(false))
			.onComplete(() => setWorking(false));
	}

	return (
		<div className="flex flex-col h-full p-4 bg-gray-100 rounded-lg shadow-md">
			<h3 className="text-xl font-semibold text-gray-800 mb-4">Chat Bot</h3>
			<div className="flex-grow overflow-y-auto mb-4 border-t border-b border-gray-300 py-2">
				<MessageList messages={messages} />
			</div>
			<MessageInput onSubmit={e => sendMessage(e.detail.value)} className="w-full" />
		</div>
	)
}