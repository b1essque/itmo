#include "leftwindow.h"

LeftWindow::LeftWindow(QWidget *parent) : QWidget(parent)
{
	QVBoxLayout *layout = new QVBoxLayout(this);
	QHBoxLayout *hlayout = new QHBoxLayout;

	QString rootPath = QDir::currentPath();
	m_model = new QFileSystemModel(this);
	m_model->setFilter(QDir::AllEntries | QDir::NoDotAndDotDot | QDir::AllDirs | QDir::Files);
	m_model->setRootPath(rootPath);

	m_pathEdit = new QLineEdit();
	m_pathEdit->setPlaceholderText("Введите путь или выберите");
	m_pathEdit->setText(rootPath);
	hlayout->addWidget(m_pathEdit);
	layout->addLayout(hlayout);

	connect(
		m_pathEdit,
		&QLineEdit::returnPressed,
		this,
		[=]()
		{
			QString path = m_pathEdit->text().trimmed();
			QFileInfo info(path);
			if (info.exists() && info.isDir())
			{
				QModelIndex index = m_model->index(path);
				if (index.isValid())
					m_treeView->setRootIndex(index);
			}
			else
				QMessageBox::warning(this, "Ошибка", "Папка не существует:\n" + path);
		});

	m_treeView = new QTreeView();
	layout->addWidget(m_treeView);
	m_treeView->setModel(m_model);
	m_treeView->setSortingEnabled(true);
	m_treeView->sortByColumn(0, Qt::AscendingOrder);
	m_treeView->setSelectionMode(QAbstractItemView::ExtendedSelection);
	m_treeView->setRootIndex(m_model->index(QDir::currentPath()));
	m_treeView->setColumnHidden(2, true);

	connect(
		m_treeView,
		&QTreeView::activated,
		this,
		[=](const QModelIndex &index)
		{
			QFileInfo info = m_model->fileInfo(index);
			if (info.isDir())
			{
				m_treeView->setRootIndex(index);
				m_pathEdit->setText(m_model->filePath(index));
			}
		});

	QPushButton *buttonPath = new QPushButton("Обзор");
	hlayout->addWidget(buttonPath);

	connect(
		buttonPath,
		&QPushButton::clicked,
		this,
		[=]()
		{
			QString dir = QFileDialog::getExistingDirectory(nullptr, "Выберите папку", QDir::currentPath());
			if (!dir.isEmpty())
			{
				m_pathEdit->setText(dir);
				QModelIndex index = m_model->index(dir);
				if (index.isValid())
					m_treeView->setRootIndex(index);
			}
			else
				QMessageBox::warning(this, "Ошибка", "Директория не выбрана.");
		});

	QPushButton *backButton = new QPushButton("Назад");
	backButton->setShortcut(QKeySequence(Qt::ALT | Qt::Key_Left));	 
	hlayout->addWidget(backButton);

	connect(
		backButton,
		&QPushButton::clicked,
		this,
		[=]()
		{
			QModelIndex currentRoot = m_treeView->rootIndex();
			if (!currentRoot.isValid())
				return;

			QString currentPath = m_model->filePath(currentRoot);
			QDir dir(currentPath);

			if (dir.cdUp())
			{
				QString parentPath = dir.absolutePath();
				QModelIndex parentIndex = m_model->index(parentPath);

				if (parentIndex.isValid())
				{
					m_treeView->setRootIndex(parentIndex);
					m_pathEdit->setText(parentPath);
				}
			}
			else
			{
				m_treeView->setRootIndex(m_model->index(""));
				m_pathEdit->setText("Диски");
				m_model->setRootPath(QDir::currentPath());
			}
		});
}

QString LeftWindow::getCurrentPath() const
{
	if (!m_treeView || !m_model)
		return "";
	return m_model->filePath(m_treeView->rootIndex());
}

void LeftWindow::copyFiles(const QVariant &files)
{
	QVariantList list = files.toList();
	QString targetDir = m_model->filePath(m_treeView->rootIndex());

	if (!QDir(targetDir).exists())
	{
		QMessageBox::warning(this, "Ошибка", "Каталог назначения не существует:\n" + targetDir);
		return;
	}

	for (int i = 0; i < list.size(); ++i)
	{
		QVariantMap m = list[i].toMap();
		QString name = m["name"].toString();
		QByteArray data = m["data"].toByteArray();
		QString filePath = targetDir + QDir::separator() + name;

		QFile out(filePath);
		if (!out.open(QIODevice::WriteOnly))
		{
			QMessageBox::warning(this, "Ошибка записи", "Не удалось создать файл:\n" + filePath + "\nОшибка: " + out.errorString());
			continue;
		}

		out.write(data);
		out.close();
	}

	QModelIndex index = m_model->index(targetDir);
	m_treeView->setRootIndex(QModelIndex());
	m_treeView->setRootIndex(index);
}

void LeftWindow::openAndSelectFile(const QString &filePath)
{
	QFileInfo info(filePath);
	if (!info.exists() || !info.isFile())
		return;

	QString dirPath = info.absolutePath();
	QModelIndex dirIndex = m_model->index(dirPath);
	if (!dirIndex.isValid())
		return;

	m_treeView->setRootIndex(dirIndex);
	m_pathEdit->setText(dirPath);

	QModelIndex fileIndex = m_model->index(filePath);
	if (fileIndex.isValid())
	{
		m_treeView->setCurrentIndex(fileIndex);
		emit fatFileSelected(info.absoluteFilePath());
	}
}

void LeftWindow::processMount()
{
	QModelIndex index = m_treeView->currentIndex();
	if (!index.isValid())
		return;

	QFileInfo info = m_model->fileInfo(index);
	if (!info.exists())
		return;

	if (info.isFile())
		emit fatFileSelected(info.absoluteFilePath());
	else if (info.isDir())
	{
		QMessageBox::warning(this, "Ошибка", "Невозможно открыть директорию");
		return;
	}
}

void LeftWindow::createDirectory()
{
	QString currentPath = m_model->filePath(m_treeView->rootIndex());
	if (currentPath.isEmpty())
	{
		QMessageBox::warning(this, "Ошибка", "Не удалось определить текущую директорию.");
		return;
	}

	bool ok;
	QString dirName = QInputDialog::getText(this, "Создать папку", "Введите имя новой папки:", QLineEdit::Normal, "", &ok);
	QString trimmedName = dirName.trimmed();

	if (ok && !trimmedName.isEmpty())
	{
		QDir dir(currentPath);
		if (dir.mkdir(trimmedName))
		{
			QModelIndex index = m_model->index(currentPath);
			m_treeView->setRootIndex(index);
		}
		else
			QMessageBox::warning(this, "Ошибка", "Не удалось создать папку:\n" + dir.absoluteFilePath(dirName));
	}
}

void LeftWindow::deleteSelectedItems()
{
	QModelIndexList selectedIndexes = m_treeView->selectionModel()->selectedIndexes();

	if (selectedIndexes.isEmpty())
	{
		QMessageBox::warning(this, "Удаление", "Нет выбранных элементов для удаления.");
		return;
	}

	auto reply =
		QMessageBox::question(this, "Удаление", "Вы действительно хотите удалить выбранные элементы?", QMessageBox::Yes | QMessageBox::No);
	if (reply != QMessageBox::Yes)
		return;

	QSet< QString > deletedPaths;

	for (int i = 0; i < selectedIndexes.size(); ++i)
	{
		const QModelIndex &index = selectedIndexes[i];
		if (!index.isValid())
			continue;

		QFileInfo info = m_model->fileInfo(index);
		QString path = info.absoluteFilePath();

		if (deletedPaths.contains(path))
			continue;

		if (!info.isWritable())
		{
			QMessageBox::warning(this, "Ошибка доступа", "Недостаточно прав для удаления:\n" + path);
			continue;
		}

		bool success = false;

		if (info.isDir())
		{
			QDir dir(path);
			success = dir.removeRecursively();
		}
		else if (info.isFile())
		{
			QFile file(path);
			success = file.remove();
		}

		if (!success)
			QMessageBox::warning(this, "Ошибка удаления", "Не удалось удалить:\n" + path);
		else
			deletedPaths.insert(path);
	}

	QModelIndex currentRoot = m_treeView->rootIndex();
	m_treeView->setRootIndex(QModelIndex());
	m_treeView->setRootIndex(currentRoot);
}

void LeftWindow::calculateDirectorySizes()
{
	QModelIndexList selectedIndexes = m_treeView->selectionModel()->selectedRows(0);
	QList< QFileInfo > dirsToCheck;

	if (!selectedIndexes.isEmpty())
	{
		for (int i = 0; i < selectedIndexes.size(); ++i)
		{
			QFileInfo info = m_model->fileInfo(selectedIndexes[i]);
			if (info.isDir())
				dirsToCheck.append(info);
		}
	}
	else
	{
		QFileInfo currentInfo = m_model->fileInfo(m_treeView->currentIndex());
		if (currentInfo.isDir())
			dirsToCheck.append(currentInfo);
	}

	if (dirsToCheck.isEmpty())
	{
		QMessageBox::information(this, "Размер", "Нет выбранных директорий для анализа.");
		return;
	}

	QString result;
	for (int i = 0; i < dirsToCheck.size(); ++i)
	{
		const QFileInfo &dirInfo = dirsToCheck[i];
		quint64 size = 0;
		QDirIterator it(dirInfo.absoluteFilePath(), QDir::Dirs | QDir::Files | QDir::NoDotAndDotDot, QDirIterator::Subdirectories);
		while (it.hasNext())
		{
			it.next();
			QFileInfo fileInfo = it.fileInfo();
			if (fileInfo.isFile())
				size += fileInfo.size();
		}
		QString formattedSize = QLocale().toString(size);
		result += QString("%1: %2 байт\n").arg(dirInfo.absoluteFilePath(), formattedSize);
	}

	QMessageBox::information(this, "Размер директорий", result.trimmed());
}

void LeftWindow::processImageMount(const QString &filePath)
{
	if (filePath.isEmpty())
		return;

	QFileInfo info(filePath);

	if (!info.exists())
	{
		QMessageBox::warning(this, "Ошибка", "Файл или директория не существует.");
		return;
	}

	if (info.isFile())
		openAndSelectFile(info.absoluteFilePath());
	else if (info.isDir())
	{
		QMessageBox::warning(this, "Ошибка", "Невозможно открыть директорию.");
		return;
	}
	else
	{
		QMessageBox::warning(this, "Ошибка", "Неизвестный тип объекта.");
		return;
	}
}
