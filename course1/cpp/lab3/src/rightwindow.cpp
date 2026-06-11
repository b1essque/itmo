#include "rightwindow.h"

RightWindow::RightWindow(QWidget *parent) : QWidget(parent)
{
	QVBoxLayout *layout = new QVBoxLayout(this);

	QHBoxLayout *buttonLayout = new QHBoxLayout();
	QPushButton *backButton = new QPushButton("Назад", this);
	buttonLayout->addWidget(backButton);
	layout->addLayout(buttonLayout);
	backButton->setShortcut(QKeySequence(Qt::CTRL | Qt::Key_Left));	
	connect(backButton, &QPushButton::clicked, this, &RightWindow::backButton);

	m_treeView = new QTreeView(this);
	m_model = new FatModel(this);

	m_treeView->setModel(m_model);
	m_treeView->setSelectionMode(QAbstractItemView::ExtendedSelection);
	layout->addWidget(m_treeView);
	connect(m_treeView, &QTreeView::activated, this, &RightWindow::doubleClick);
}

void RightWindow::doubleClick(const QModelIndex &index)
{
	QModelIndex typeIndex = index.siblingAtColumn(1);
	QString type = m_model->data(typeIndex, Qt::DisplayRole).toString();
	if (type == "Dir")
	{
		m_treeView->setRootIndex(index);
	}
}

void RightWindow::backButton()
{
	QModelIndex currentIndex = m_treeView->rootIndex();
	m_treeView->setRootIndex(currentIndex.parent());
}

void RightWindow::openFatFromPath(const QString &filePath)
{
	if (!m_model->loadFromFile(filePath))
	{
		QMessageBox::warning(
			this,
			"Ошибка",
			"Файл не является допустимым образом FAT или "
			"содержит неподдерживаемую файловую систему.");
		m_model->clear();
		m_treeView->update();
	}
}

QModelIndexList RightWindow::getSelectedIndexes() const
{
	QItemSelectionModel *selection = m_treeView->selectionModel();
	if (selection->hasSelection())
		return selection->selectedRows(0);
	else
	{
		QModelIndex current = m_treeView->currentIndex();
		return current.isValid() ? QModelIndexList() << current : QModelIndexList();
	}
}

QModelIndex RightWindow::getCurrentIndex() const
{
	return m_treeView->currentIndex();
}

void RightWindow::copyFiles(const QModelIndexList &index, const QString &destDir)
{
	if (index.isEmpty())
	{
		QMessageBox::warning(this, "Ошибка", "Нет файлов для копирования");
		return;
	}

	FatModel *fatModel = qobject_cast< FatModel * >(m_treeView->model());

	for (int i = 0; i < index.size(); ++i)
	{
		const QModelIndex &idx = index[i];

		QString name = fatModel->data(idx.sibling(idx.row(), 0), Qt::DisplayRole).toString();
		if (name.startsWith("[DELETED] "))
		{
			QMessageBox::warning(this, "Ошибка", "Не удалось скопировать файл: " + name);
			continue;
		}

		QByteArray data = fatModel->getFileData(idx);
		if (data.isEmpty())
			continue;

		QFileInfo fileInfo(destDir + "/" + name);
		if (fileInfo.exists())
		{
			auto reply = QMessageBox::question(
				this,
				"Файл существует",
				"Файл \"" + name + "\" уже существует. Перезаписать?",
				QMessageBox::Yes | QMessageBox::No | QMessageBox::Cancel);
			if (reply == QMessageBox::Cancel)
				break;
			if (reply == QMessageBox::No)
				continue;
		}

		QFile file(fileInfo.absoluteFilePath());
		if (!file.open(QIODevice::WriteOnly))
		{
			auto reply = QMessageBox::critical(
				this,
				"Ошибка записи",
				"Не удалось записать файл:\n" + fileInfo.absoluteFilePath() + "\nОшибка: " + file.errorString(),
				QMessageBox::Abort | QMessageBox::Retry | QMessageBox::Ignore);
			if (reply == QMessageBox::Abort)
				break;
			if (reply == QMessageBox::Retry)
			{
				if (!file.open(QIODevice::WriteOnly))
				{
					QMessageBox::warning(this, "Ошибка", "Повторная попытка записи не удалась.");
					continue;
				}
			}
			else if (reply == QMessageBox::Ignore)
				continue;
		}

		file.write(data);
		file.close();
	}
}
