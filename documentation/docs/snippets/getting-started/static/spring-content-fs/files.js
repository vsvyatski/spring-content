const fileRows = () => document.getElementById('file-rows');
const summaryInput = () => document.getElementById('summary');
const fileInput = () => document.getElementById('file');

function contentHref(file) {
	if (file._links?.content?.href) {
		return file._links.content.href;
	}
	if (file._links?.self?.href) {
		return file._links.self.href;
	}
	return `/files/${file.id}`;
}

function appendTextCell(row, text) {
	const cell = document.createElement('td');
	cell.textContent = text ?? '';
	row.appendChild(cell);
}

function renderFileRow(file) {
	const row = document.createElement('tr');
	const nameCell = document.createElement('td');
	const link = document.createElement('a');
	link.href = contentHref(file);
	link.download = file.name ?? '';
	link.type = file.contentMimeType ?? 'application/octet-stream';
	link.textContent = file.name ?? '';
	nameCell.appendChild(link);
	row.appendChild(nameCell);
	appendTextCell(row, String(file.contentLength ?? ''));
	appendTextCell(row, file.created ?? '');
	appendTextCell(row, file.summary ?? '');
	return row;
}

export async function loadFiles() {
	const response = await fetch('/files/');
	if (!response.ok) {
		throw new Error(`Failed to list files: ${response.status}`);
	}
	const data = await response.json();
	const files = data._embedded?.files ?? [];
	const tbody = fileRows();
	tbody.replaceChildren();
	for (const file of files) {
		tbody.appendChild(renderFileRow(file));
	}
}

export async function upload() {
	const chosen = fileInput().files[0];
	if (!chosen) {
		return;
	}
	const create = await fetch('/files/', {
		method: 'POST',
		headers: {
			Accept: 'application/hal+json',
			'Content-Type': 'application/json',
		},
		body: JSON.stringify({ name: chosen.name, summary: summaryInput().value }),
	});
	if (!create.ok) {
		throw new Error(`Failed to create file entity: ${create.status}`);
	}
	const location = create.headers.get('Location');
	if (!location) {
		throw new Error('Missing Location header from POST /files/');
	}
	const formData = new FormData();
	formData.append('file', chosen);
	const put = await fetch(location, { method: 'PUT', body: formData });
	if (!put.ok) {
		throw new Error(`Failed to upload content: ${put.status}`);
	}
	summaryInput().value = '';
	fileInput().value = '';
	await loadFiles();
}

document.getElementById('upload').addEventListener('click', () => {
	upload().catch((err) => console.error(err));
});

loadFiles().catch((err) => console.error(err));